package com.concurrent.booking;

import com.concurrent.booking.config.DatabaseConfig;
import com.concurrent.booking.config.RedisConfig;
import com.concurrent.booking.dao.SeatDAO;
import com.concurrent.booking.dao.ShowDAO;
import com.concurrent.booking.dao.UserDAO;
import com.concurrent.booking.exception.SeatAlreadyBookedException;
import com.concurrent.booking.model.Seat;
import com.concurrent.booking.model.Show;
import com.concurrent.booking.model.User;
import com.concurrent.booking.service.BookingService;

import java.util.List;
import java.util.Scanner;

public class App {
    private static final UserDAO userDAO = new UserDAO();
    private static final ShowDAO showDAO = new ShowDAO();
    private static final SeatDAO seatDAO = new SeatDAO();
    private static final BookingService bookingService = new BookingService();
    private static User currentUser = null;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("================================================");
        System.out.println("  CONCURRENT SEAT BOOKING SYSTEM - HELLO!");
        System.out.println("================================================");

        // Auto-initialize database schema if tables don't exist
        DatabaseConfig.initializeDatabase();

        try {
            while (true) {
                if (currentUser == null) {
                    showAuthMenu(scanner);
                } else {
                    showMainMenu(scanner);
                }
            }
        } finally {
            scanner.close();
            // Clean up pools
            DatabaseConfig.closePool();
            RedisConfig.closePool();
            System.out.println("Thank you for using the system!");
        }
    }

    private static void showAuthMenu(Scanner scanner) {
        System.out.println("\n--- Authentication Menu ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
        int choice = getIntInput(scanner);

        switch (choice) {
            case 1:
                register(scanner);
                break;
            case 2:
                login(scanner);
                break;
            case 0:
                System.out.println("Exiting...");
                System.exit(0);
            default:
                System.out.println("Invalid choice. Try again.");
        }
    }

    private static void showMainMenu(Scanner scanner) {
        System.out.println("\n--- Main Menu (Logged in as: " + currentUser.getUsername() + ") ---");
        System.out.println("1. View Shows");
        System.out.println("2. View Seats & Book");
        System.out.println("3. Logout");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
        int choice = getIntInput(scanner);

        switch (choice) {
            case 1:
                viewShows();
                break;
            case 2:
                viewAndBookSeats(scanner);
                break;
            case 3:
                currentUser = null;
                System.out.println("Logged out successfully.");
                break;
            case 0:
                System.out.println("Exiting...");
                System.exit(0);
            default:
                System.out.println("Invalid choice. Try again.");
        }
    }

    private static void register(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.next();
        System.out.print("Enter password: ");
        String password = scanner.next();

        if (userDAO.register(username, password)) {
            System.out.println("Registration successful! You can now log in.");
        } else {
            System.out.println("Registration failed. Username might already exist.");
        }
    }

    private static void login(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.next();
        System.out.print("Enter password: ");
        String password = scanner.next();

        User user = userDAO.login(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("Login successful! Welcome " + user.getUsername());
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private static void viewShows() {
        List<Show> shows = showDAO.getAllShows();
        System.out.println("\nAvailable Shows:");
        System.out.println("+---------+----------------------+---------------------+");
        System.out.println("| Show ID | Title                | Show Time           |");
        System.out.println("+---------+----------------------+---------------------+");
        for (Show show : shows) {
            System.out.printf("| %-7d | %-20s | %-19s |\n",
                    show.getShowId(), show.getTitle(), show.getShowTime());
        }
        System.out.println("+---------+----------------------+---------------------+");
    }

    private static void viewAndBookSeats(Scanner scanner) {
        viewShows();
        System.out.print("Enter Show ID to view seats: ");
        int showId = getIntInput(scanner);

        List<Seat> seats = seatDAO.getSeatsByShow(showId);
        if (seats.isEmpty()) {
            System.out.println("No seats found for this show.");
            return;
        }

        System.out.println("\nSeats for Show ID " + showId + ":");
        System.out.println("+---------+-------------+---------+-----------+");
        System.out.println("| Seat ID | Seat Number | Price   | Status    |");
        System.out.println("+---------+-------------+---------+-----------+");
        for (Seat seat : seats) {
            System.out.printf("| %-7d | %-11s | %-7.2f | %-9s |\n",
                    seat.getSeatId(), seat.getSeatNumber(), seat.getPrice(), seat.getStatus());
        }
        System.out.println("+---------+-------------+---------+-----------+");

        System.out.print("\nEnter Seat ID to book (or 0 to go back): ");
        int seatId = getIntInput(scanner);
        if (seatId == 0) return;

        try {
            System.out.println("Processing booking request...");
            boolean success = bookingService.bookSeat(currentUser.getUserId(), seatId);
            if (success) {
                System.out.println("SUCCESS! Seat booked successfully.");
            }
        } catch (SeatAlreadyBookedException e) {
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static int getIntInput(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}
