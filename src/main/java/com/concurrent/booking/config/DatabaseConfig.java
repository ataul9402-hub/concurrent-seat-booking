package com.concurrent.booking.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {
    private static HikariDataSource dataSource;

    static {
        try {
            // Read database config from environment variables (for Docker Support) or use defaults
            String host = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "localhost";
            String port = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : "3306";
            String dbName = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : "hotel_db";
            String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "root";
            String password = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "mallick2005";

            String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true";

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(user);
            config.setPassword(password);
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");

            // HikariCP Tuning Parameters
            config.setMaximumPoolSize(10); // Maximum connections in pool
            config.setMinimumIdle(2);      // Minimum idle connections
            config.setConnectionTimeout(30000); // 30 seconds wait timeout for a connection
            config.setIdleTimeout(600000);      // 10 minutes idle timeout
            config.setMaxLifetime(1800000);     // 30 minutes connection lifetime

            dataSource = new HikariDataSource(config);
        } catch (Exception e) {
            System.err.println("Error initializing HikariCP DataSource: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void initializeDatabase() {
        System.out.println("Checking and initializing database schema...");
        String host = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "localhost";
        String port = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : "3306";
        String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "root";
        String password = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "mallick2005";

        String mysqlUrl = "jdbc:mysql://" + host + ":" + port + "/?useSSL=false&allowPublicKeyRetrieval=true";

        try (Connection conn = DriverManager.getConnection(mysqlUrl, user, password);
             Statement stmt = conn.createStatement()) {
            
            // Create database if not exists
            stmt.execute("CREATE DATABASE IF NOT EXISTS hotel_db");
            System.out.println("Database 'hotel_db' ensured.");
            
        } catch (SQLException e) {
            System.err.println("Failed to ensure database exists: " + e.getMessage());
            return;
        }

        // Run schema.sql script
        try (Connection conn = getConnection()) {
            String schemaContent = new String(Files.readAllBytes(Paths.get("schema.sql")), StandardCharsets.UTF_8);
            String[] queries = schemaContent.split(";");
            
            try (Statement stmt = conn.createStatement()) {
                for (String query : queries) {
                    String trimmed = query.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
            System.out.println("Database schema and test data successfully initialized locally!");
        } catch (Exception e) {
            System.err.println("Error initializing database schema from schema.sql: " + e.getMessage());
        }
    }

    public static void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
