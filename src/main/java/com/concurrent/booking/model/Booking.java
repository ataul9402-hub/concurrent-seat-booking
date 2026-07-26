package com.concurrent.booking.model;

import java.time.LocalDateTime;

public class Booking {
    private int bookingId;
    private int userId;
    private int seatId;
    private LocalDateTime bookingTime;

    public Booking() {}

    public Booking(int bookingId, int userId, int seatId, LocalDateTime bookingTime) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.seatId = seatId;
        this.bookingTime = bookingTime;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId=" + bookingId +
                ", userId=" + userId +
                ", seatId=" + seatId +
                ", bookingTime=" + bookingTime +
                '}';
    }
}
