package com.concurrent.booking.service;

import com.concurrent.booking.config.DatabaseConfig;
import com.concurrent.booking.config.RedisConfig;
import com.concurrent.booking.dao.BookingDAO;
import com.concurrent.booking.dao.SeatDAO;
import com.concurrent.booking.exception.SeatAlreadyBookedException;
import com.concurrent.booking.model.Seat;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.SetParams;

import java.sql.Connection;
import java.sql.SQLException;

public class BookingService {
    private final SeatDAO seatDAO = new SeatDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    /**
     * Attempts to book a seat for a user.
     * Integrates Redis TTL lock and JDBC Transactions with Row-level locking.
     */
    public boolean bookSeat(int userId, int seatId) throws SeatAlreadyBookedException {
        String redisKey = "seat:" + seatId + ":locked";
        boolean redisLockAcquired = false;

        // 1. Redis Temporary Seat Hold (TTL lock of 5 minutes)
        try (Jedis jedis = RedisConfig.getJedis()) {
            if (jedis != null) {
                // Set if not exists (NX) with expiry (PX) of 300,000 milliseconds (5 minutes)
                SetParams params = SetParams.setParams().nx().px(300000);
                String lockResult = jedis.set(redisKey, String.valueOf(userId), params);

                if (!"OK".equals(lockResult)) {
                    throw new SeatAlreadyBookedException("Seat is temporarily locked by another user (Redis Hold).");
                }
                redisLockAcquired = true;
            }
        } catch (SeatAlreadyBookedException e) {
            throw e;
        } catch (Exception e) {
            // Log Redis issues but let the flow continue to database verification (soft fallback)
            System.err.println("[WARN] Redis is down or unavailable. Falling back to DB locking. Error: " + e.getMessage());
        }

        // 2. Database Transaction Layer
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            
            // Set transaction isolation level (READ COMMITTED is suitable since SELECT FOR UPDATE locks the row)
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            
            // Turn off auto-commit to start transaction
            conn.setAutoCommit(false);

            // Step 2.1: Fetch seat with row-level lock (SELECT ... FOR UPDATE)
            Seat seat = seatDAO.getSeatByIdForUpdate(conn, seatId);
            if (seat == null) {
                throw new SQLException("Seat not found.");
            }

            // Step 2.2: Verify availability
            if (!"AVAILABLE".equals(seat.getStatus())) {
                throw new SeatAlreadyBookedException("Seat " + seat.getSeatNumber() + " is already booked in MySQL.");
            }

            // Step 2.3: Update seat status to BOOKED
            seatDAO.updateSeatStatus(conn, seatId, "BOOKED");

            // Step 2.4: Create booking record
            bookingDAO.createBooking(conn, userId, seatId);

            // Step 2.5: Commit transaction
            conn.commit();
            
            // Successful booking: Delete Redis temporary lock key since booking is now permanent in MySQL
            if (redisLockAcquired) {
                try (Jedis jedis = RedisConfig.getJedis()) {
                    if (jedis != null) {
                        jedis.del(redisKey);
                    }
                } catch (Exception re) {
                    System.err.println("[WARN] Failed to delete Redis lock after successful booking: " + re.getMessage());
                }
            }

            return true;

        } catch (Exception e) {
            // Rollback transaction on failure
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }

            // Delete Redis temporary lock key on failure so others can try booking
            if (redisLockAcquired) {
                try (Jedis jedis = RedisConfig.getJedis()) {
                    if (jedis != null) {
                        jedis.del(redisKey);
                    }
                } catch (Exception re) {
                    System.err.println("[WARN] Failed to release Redis lock on failure: " + re.getMessage());
                }
            }

            if (e instanceof SeatAlreadyBookedException) {
                throw (SeatAlreadyBookedException) e;
            } else {
                throw new RuntimeException("Database error during booking: " + e.getMessage(), e);
            }
        } finally {
            // Return connection to pool
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset connection to auto-commit default
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }
}
