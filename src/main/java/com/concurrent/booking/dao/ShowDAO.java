package com.concurrent.booking.dao;

import com.concurrent.booking.config.DatabaseConfig;
import com.concurrent.booking.model.Show;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ShowDAO {

    public List<Show> getAllShows() {
        List<Show> shows = new ArrayList<>();
        String sql = "SELECT show_id, title, show_time FROM shows ORDER BY show_time ASC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Show show = new Show(
                        rs.getInt("show_id"),
                        rs.getString("title"),
                        rs.getObject("show_time", LocalDateTime.class)
                );
                shows.add(show);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching shows: " + e.getMessage());
        }
        return shows;
    }
}
