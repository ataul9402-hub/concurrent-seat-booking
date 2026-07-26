package com.concurrent.booking;

import com.concurrent.booking.config.DatabaseConfig;
import com.concurrent.booking.config.RedisConfig;
import com.concurrent.booking.exception.SeatAlreadyBookedException;
import com.concurrent.booking.service.BookingService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {

    public static void main(String[] args) {
        System.out.println("=== Starting Concurrent Booking Test ===");
        
        // Auto-initialize the database schema if tables don't exist
        DatabaseConfig.initializeDatabase();
        
        // Reset seat 1 status to AVAILABLE and delete existing booking for seat 1
        resetTestData();

        BookingService bookingService = new BookingService();
        int numberOfThreads = 20;
        int targetSeatId = 1; // Testing on seat 1 (A1 of Inception)

        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(1); // Ensures all threads start at the same time
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 1; i <= numberOfThreads; i++) {
            final int userId = (i % 3) + 1; // Cycles through user_id 1, 2, and 3
            final int threadId = i;
            executor.submit(() -> {
                try {
                    latch.await(); // Wait for all threads to be ready
                    boolean success = bookingService.bookSeat(userId, targetSeatId);
                    if (success) {
                        successCount.incrementAndGet();
                        System.out.println("Thread " + threadId + " (User " + userId + "): BOOKING SUCCESSFUL!");
                    }
                } catch (SeatAlreadyBookedException e) {
                    failureCount.incrementAndGet();
                    System.out.println("Thread " + threadId + " (User " + userId + "): BOOKING FAILED - " + e.getMessage());
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.out.println("Thread " + threadId + " (User " + userId + "): SYSTEM ERROR - " + e.getMessage());
                }
            });
        }

        // Start all threads simultaneously
        latch.countDown();

        // Shut down executor and wait for execution to finish
        executor.shutdown();
        while (!executor.isTerminated()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\n=== Concurrency Test Summary ===");
        System.out.println("Total Threads: " + numberOfThreads);
        System.out.println("Successful Bookings: " + successCount.get());
        System.out.println("Failed/Rejected Bookings: " + failureCount.get());
        
        // Close Database and Redis connection pools cleanly
        DatabaseConfig.closePool();
        RedisConfig.closePool();
    }

    private static void resetTestData() {
        System.out.println("Resetting data for Seat ID 1...");
        String deleteBookingSql = "DELETE FROM bookings WHERE seat_id = 1";
        String updateSeatSql = "UPDATE seats SET status = 'AVAILABLE' WHERE seat_id = 1";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt1 = conn.prepareStatement(deleteBookingSql);
             PreparedStatement stmt2 = conn.prepareStatement(updateSeatSql)) {
            
            stmt1.executeUpdate();
            stmt2.executeUpdate();
            System.out.println("Reset complete.");
        } catch (SQLException e) {
            System.err.println("Failed to reset test data: " + e.getMessage());
        }
    }
}
