package com.concurrent.booking.dao;

import com.concurrent.booking.config.DatabaseConfig;
import com.concurrent.booking.model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    /**
     * Fetches all seats for a given show_id.
     * Uses PreparedStatement.
     */
    public List<Seat> getSeatsByShow(int showId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT seat_id, show_id, seat_number, price, status FROM seats WHERE show_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, showId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Seat seat = new Seat(
                            rs.getInt("seat_id"),
                            rs.getInt("show_id"),
                            rs.getString("seat_number"),
                            rs.getBigDecimal("price"),
                            rs.getString("status")
                    );
                    seats.add(seat);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching seats: " + e.getMessage());
        }
        return seats;
    }

    /**
     * Fetches a seat by ID and locks the row for updating using row-level locking (SELECT ... FOR UPDATE).
     * Must be executed within a transaction, hence using the passed connection.
     */
    public Seat getSeatByIdForUpdate(Connection conn, int seatId) throws SQLException {
        String sql = "SELECT seat_id, show_id, seat_number, price, status FROM seats WHERE seat_id = ? FOR UPDATE";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, seatId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Seat(
                            rs.getInt("seat_id"),
                            rs.getInt("show_id"),
                            rs.getString("seat_number"),
                            rs.getBigDecimal("price"),
                            rs.getString("status")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Updates the status of a seat.
     * Must be executed within a transaction, hence using the passed connection.
     */
    public boolean updateSeatStatus(Connection conn, int seatId, String status) throws SQLException {
        String sql = "UPDATE seats SET status = ? WHERE seat_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, seatId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}
