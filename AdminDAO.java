package dao;

import model.Bus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * AdminDAO handles admin login and delegates bus management
 * (add, update, delete) operations to BusDAO.
 */
public class AdminDAO {

    // ---------------- Admin login ----------------
    public static boolean validateAdmin(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM admin WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean login(String username, String password) {
        return validateAdmin(username, password);
    }

    // ---------------- Add a new bus ----------------
    public static Long addBus(Bus bus) {
        return BusDAO.addBus(bus); // Delegates to BusDAO
    }

    // ---------------- Update an existing bus ----------------
    public static Long updateBus(Bus bus) {
        return BusDAO.updateBus(bus); // Delegates to BusDAO
    }

    // ---------------- Delete a bus ----------------
    public static boolean deleteBus(int busId) {
        return BusDAO.deleteBus(busId); // Delegates to BusDAO
    }

    // ---------------- Test main method ----------------
    public static void main(String[] args) {
        // Test admin login
        boolean loginSuccess = login("admin", "admin123");
        System.out.println("Admin login successful? " + loginSuccess);

        // Test adding a bus
        Bus bus = new Bus();
        bus.setBusName("Fast Kerala");
        bus.setBusType("AC");
        bus.setSeats(40);
        bus.setOrigin("Kochi");
        bus.setDestination("Kozhikode");
        bus.setDepartureTime("08:00");
        bus.setArrivalTime("14:00");
        bus.setRoute("Kochi-Kozhikode");
        bus.setFarePerKm(12.5);
        bus.setTotalDistance(500);
        bus.setStops("[{\"stop\":\"Kochi\",\"dist\":0,\"time\":\"08:00\"}," +
                     "{\"stop\":\"Thrissur\",\"dist\":100,\"time\":\"10:00\"}," +
                     "{\"stop\":\"Kozhikode\",\"dist\":500,\"time\":\"14:00\"}]"); // JSON stops example

        boolean added = addBus(bus)>0;

        // Test updating a bus (use a valid busId from your DB)
        bus.setBusId(1); // assume ID 1 exists
        bus.setBusName("Super Fast Kerala");
        bus.setBusType("Premium AC");
        bus.setSeats(35);
        bus.setFarePerKm(15.0);
        boolean updated = updateBus(bus)>0;

        // Test deleting a bus (use a valid busId from your DB)
        boolean deleted = deleteBus(1);
    }
}
