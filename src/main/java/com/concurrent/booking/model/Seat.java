package com.concurrent.booking.model;

import java.math.BigDecimal;

public class Seat {
    private int seatId;
    private int showId;
    private String seatNumber;
    private BigDecimal price;
    private String status; // "AVAILABLE" or "BOOKED"

    public Seat() {}

    public Seat(int seatId, int showId, String seatNumber, BigDecimal price, String status) {
        this.seatId = seatId;
        this.showId = showId;
        this.seatNumber = seatNumber;
        this.price = price;
        this.status = status;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "seatId=" + seatId +
                ", showId=" + showId +
                ", seatNumber='" + seatNumber + '\'' +
                ", price=" + price +
                ", status='" + status + '\'' +
                '}';
    }
}
