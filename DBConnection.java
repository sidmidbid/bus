package dao;

import java.sql.Connection;      // Required
import java.sql.DriverManager;   // Required


public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/BusBookingSystem";
    private static final String USER = "root";
    private static final String PASS = "root123";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        Connection con = DBConnection.getConnection();
        if(con != null) {
            System.out.println("Connection Successful!");
        } else {
            System.out.println("Connection Failed!");
        }
    }
}
