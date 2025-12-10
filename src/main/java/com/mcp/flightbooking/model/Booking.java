package com.mcp.flightbooking.model;

import java.time.LocalDateTime;

public class Booking {
    private String bookingReference;
    private String passengerName;
    private String passengerEmail;
    private Flight flight;
    private LocalDateTime bookingTime;
    private String status;
    private double totalPrice;

    public Booking(String bookingReference, String passengerName, String passengerEmail,
                   Flight flight, LocalDateTime bookingTime, String status, double totalPrice) {
        this.bookingReference = bookingReference;
        this.passengerName = passengerName;
        this.passengerEmail = passengerEmail;
        this.flight = flight;
        this.bookingTime = bookingTime;
        this.status = status;
        this.totalPrice = totalPrice;
    }

    // Getters and setters
    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }

    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }

    public LocalDateTime getBookingTime() { return bookingTime; }
    public void setBookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}
