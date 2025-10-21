package model;

import java.time.LocalDate;

/**
 * Represents a bus booking made by a passenger.
 * Includes seat information, route, fare, and dates.
 */
public class Booking {

    private int bookingId;
    private int userId;
    private int busId;

    // For backward compatibility: single seat number
    private int seatNumber;

    private LocalDate journeyDate; // Date of the journey
    private int seats;             // Total number of seats booked

    // Route info
    private String origin;
    private String destination;
    private int distance;      // in km
    private double fare;       // total fare stored in DB

    // Comma-separated contiguous seat numbers (e.g., "11,12,13")
    private String seatNumbers;

    // ✅ NEW: booking date (when the booking was made)
    private LocalDate bookingDate;

    // ---------- Getters & Setters ----------

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBusId() { return busId; }
    public void setBusId(int busId) { this.busId = busId; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public int getDistance() { return distance; }
    public void setDistance(int distance) { this.distance = distance; }

    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }

    /** Total fare is already stored as the total value in DB. */
    public double getTotalFare() {
        return fare;
    }

    public String getSeatNumbers() { return seatNumbers; }
    public void setSeatNumbers(String seatNumbers) { this.seatNumbers = seatNumbers; }

    // ---------- Booking Date ----------

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId +
               ", Bus ID: " + busId +
               ", Seats: " + seats +
               ", Seat Numbers: " + (seatNumbers != null ? seatNumbers : seatNumber) +
               ", From: " + origin +
               " → To: " + destination +
               " (" + distance + " km)" +
               ", Fare: ₹" + fare +
               ", Journey Date: " + journeyDate +
               ", Booking Date: " + (bookingDate != null ? bookingDate : "N/A");
    }
}
