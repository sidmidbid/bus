package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * UserDAO handles all database operations related to the 'users' table.
 */
public class UserDAO {

    /**
     * Login method: returns the user's userId if credentials are correct,
     * otherwise returns -1.
     */
    public static int login(String email, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT userId FROM users WHERE email=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email.trim());
            ps.setString(2, password.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("userId");  // ✅ return actual userId
            } else {
                return -1;  // ❌ invalid credentials
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Registration method: returns true if user is successfully added.
     */
    public static boolean register(String name, String email, String password, String phone) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (name, email, password, phone) VALUES (?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, password.trim());
            ps.setString(4, phone.trim());
            return ps.executeUpdate() > 0; // ✅ true if insert successful
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Optional: fetch user details (useful later when displaying bookings/food orders).
     */
    public static String getUserNameById(int userId) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT name FROM users WHERE userId=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // not found
    }

    // ✅ Optional: test the DAO methods
    public static void main(String[] args) {
        // Test registration (comment after first run to avoid duplicate users)
        // boolean registered = register("John Doe", "john@example.com", "1234", "9876543210");
        // System.out.println(registered ? "User registration successful!" : "Registration failed or user exists.");

        // Test login
        int userId = login("john@example.com", "1234");
        System.out.println(userId != -1 ? "Login successful! User ID: " + userId : "Login failed. Check email/password.");
    }
}
