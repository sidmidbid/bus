package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import model.Booking;

public class BookingDAO {

    /**
     * Book seats for a bus and return the generated bookingId.
     * Assigns a contiguous random block of seat numbers (e.g., "11,12,13").
     */
    public static int bookSeats(int userId,
                                int busId,
                                int seatNumber,          // kept for compatibility
                                LocalDate journeyDate,
                                int seats,
                                String origin,
                                String destination,
                                int distance,
                                double fare) {

        int totalSeatsInBus = BusDAO.getBusById(busId).getSeats();
        Random rand = new Random();

        int startSeat = 1 + rand.nextInt(Math.max(1, totalSeatsInBus - seats + 1));

        List<Integer> seatList = new ArrayList<>();
        for (int i = 0; i < seats; i++) {
            seatList.add(startSeat + i);
        }
        String seatNumbersStr = seatList.stream()
                                        .map(String::valueOf)
                                        .collect(Collectors.joining(","));

        String sql = "INSERT INTO bookings "
                   + "(userId, busId, seatNumber, journeyDate, seats, origin, "
                   + "destination, distance, fare, seat_numbers) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setInt(2, busId);
            ps.setInt(3, seatNumber);

            if (journeyDate != null) {
                ps.setDate(4, java.sql.Date.valueOf(journeyDate));
            } else {
                ps.setNull(4, Types.DATE);
            }

            ps.setInt(5, seats);
            ps.setString(6, origin);
            ps.setString(7, destination);
            ps.setInt(8, distance);
            ps.setDouble(9, fare);
            ps.setString(10, seatNumbersStr);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // generated bookingId
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error booking seats for userId=" + userId + ", busId=" + busId);
            e.printStackTrace();
        }
        return -1; // booking failed
    }

    /**
     * Retrieve all bookings for a specific user (most recent first).
     */
    public static List<Booking> getUserBookings(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE userId = ? ORDER BY journeyDate DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                bookings.add(extractBooking(rs));
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching bookings for userId=" + userId);
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Retrieve all bookings (for admin display).
     */
    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY journeyDate DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                bookings.add(extractBooking(rs));
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching all bookings");
            e.printStackTrace();
        }

        return bookings;
    }

    /**
     * Retrieve a single booking by its bookingId.
     */
    public static Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE bookingId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractBooking(rs);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching booking for bookingId=" + bookingId);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Cancel a booking by its bookingId.
     */
    public static boolean cancelBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE bookingId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.err.println("❌ Error canceling bookingId=" + bookingId);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get total revenue from all bus bookings (for admin report).
     */
    public static double getTotalBusRevenue() {
        String sql = "SELECT SUM(fare) AS total FROM bookings";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (Exception e) {
            System.err.println("❌ Error calculating total bus revenue");
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Helper method to construct a Booking object from the current ResultSet row.
     */
    private static Booking extractBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("bookingId"));
        b.setUserId(rs.getInt("userId"));
        b.setBusId(rs.getInt("busId"));
        b.setSeatNumber(rs.getInt("seatNumber"));

        java.sql.Date jDate = rs.getDate("journeyDate");
        b.setJourneyDate(jDate != null ? jDate.toLocalDate() : null);

        b.setSeats(rs.getInt("seats"));
        b.setOrigin(rs.getString("origin"));
        b.setDestination(rs.getString("destination"));
        b.setDistance(rs.getInt("distance"));
        b.setFare(rs.getDouble("fare"));
        b.setSeatNumbers(rs.getString("seat_numbers")); // contiguous seats
        return b;
    }
}
