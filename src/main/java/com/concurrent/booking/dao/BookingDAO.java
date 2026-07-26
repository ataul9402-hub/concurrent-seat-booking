package com.concurrent.booking.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BookingDAO {

    /**
     * Inserts a new booking record.
     * Must be executed within a transaction, hence using the passed connection.
     */
    public boolean createBooking(Connection conn, int userId, int seatId) throws SQLException {
        String sql = "INSERT INTO bookings (user_id, seat_id) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, seatId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}
