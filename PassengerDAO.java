package dao;

import model.Passenger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Handles database operations for passengers.
 */
public class PassengerDAO {

    /**
     * Inserts a passenger record linked to a booking.
     *
     * @param p Passenger object containing all details
     * @return true if insert succeeds, false otherwise
     */
    public static boolean addPassenger(Passenger p) {
        if (p == null) return false;

        // Make sure column names match your DB table exactly
        String sql = "INSERT INTO passengers "
                   + "(bookingId, bus_id, name, gender, age, phone) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getBookingId());   // bookingId must be set in Passenger
            ps.setInt(2, p.getBusId());       // maps to bus_id in DB
            ps.setString(3, p.getName());
            ps.setString(4, p.getGender());
            ps.setInt(5, p.getAge());
            ps.setString(6, p.getPhone());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error inserting passenger: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Private constructor to prevent instantiation
    private PassengerDAO() {}
}
