-- Create Database if not exists (for local running)
CREATE DATABASE IF NOT EXISTS hotel_db;
USE hotel_db;

-- Drop tables in reverse order of dependencies to avoid foreign key errors
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS seats;
DROP TABLE IF EXISTS shows;
DROP TABLE IF EXISTS users;

-- 1. Users Table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- 2. Shows Table
CREATE TABLE shows (
    show_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    show_time DATETIME NOT NULL
);

-- 3. Seats Table
CREATE TABLE seats (
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    show_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    status ENUM('AVAILABLE', 'BOOKED') DEFAULT 'AVAILABLE',
    FOREIGN KEY (show_id) REFERENCES shows(show_id) ON DELETE CASCADE,
    UNIQUE KEY unique_show_seat (show_id, seat_number)
);

-- 4. Bookings Table
CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    seat_id INT NOT NULL UNIQUE, -- Unique constraint guarantees a seat can only be booked once
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id) ON DELETE CASCADE
);

-- Sample Data Insertions
-- Insert Test Users
INSERT INTO users (username, password) VALUES 
('alice', 'alice123'),
('bob', 'bob123'),
('charlie', 'charlie123');

-- Insert Shows
INSERT INTO shows (title, show_time) VALUES 
('Inception', '2026-08-01 18:00:00'),
('Interstellar', '2026-08-01 21:00:00');

-- Insert Seats for Inception (show_id = 1)
INSERT INTO seats (show_id, seat_number, price, status) VALUES 
(1, 'A1', 150.00, 'AVAILABLE'),
(1, 'A2', 150.00, 'AVAILABLE'),
(1, 'A3', 150.00, 'AVAILABLE'),
(1, 'A4', 150.00, 'AVAILABLE'),
(1, 'A5', 150.00, 'AVAILABLE'),
(1, 'B1', 200.00, 'AVAILABLE'),
(1, 'B2', 200.00, 'AVAILABLE'),
(1, 'B3', 200.00, 'AVAILABLE'),
(1, 'B4', 200.00, 'AVAILABLE'),
(1, 'B5', 200.00, 'AVAILABLE');

-- Insert Seats for Interstellar (show_id = 2)
INSERT INTO seats (show_id, seat_number, price, status) VALUES 
(2, 'A1', 150.00, 'AVAILABLE'),
(2, 'A2', 150.00, 'AVAILABLE'),
(2, 'A3', 150.00, 'AVAILABLE'),
(2, 'A4', 150.00, 'AVAILABLE'),
(2, 'A5', 150.00, 'AVAILABLE'),
(2, 'B1', 200.00, 'AVAILABLE'),
(2, 'B2', 200.00, 'AVAILABLE'),
(2, 'B3', 200.00, 'AVAILABLE'),
(2, 'B4', 200.00, 'AVAILABLE'),
(2, 'B5', 200.00, 'AVAILABLE');
