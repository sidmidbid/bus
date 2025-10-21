package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.FoodOrder;

/**
 * DAO class for food orders.
 * Handles CRUD operations and admin queries.
 */
public class FoodOrderDAO {

    /**
     * Place a food order for a specific booking.
     */
    public static boolean placeOrder(int userId, int busId, int foodId, int quantity, String deliveryStop, int bookingId) {
        String sql = "INSERT INTO food_orders(user_id, bus_id, food_id, quantity, delivery_stop, booking_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, busId);
            ps.setInt(3, foodId);
            ps.setInt(4, quantity);
            ps.setString(5, deliveryStop);
            ps.setInt(6, bookingId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.err.println("❌ Error placing food order (userId=" + userId + ", bookingId=" + bookingId + ")");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all food orders for a specific booking.
     */
    public static List<FoodOrder> getOrdersByBooking(int bookingId) {
        List<FoodOrder> orders = new ArrayList<>();
        String sql = "SELECT fo.*, fm.name AS food_name, fm.price, b.busName AS busName " +
                     "FROM food_orders fo " +
                     "JOIN food_menu fm ON fo.food_id = fm.id " +
                     "JOIN buses b ON fo.bus_id = b.busId " +
                     "WHERE fo.booking_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FoodOrder order = mapResultSetToFoodOrder(rs);
                orders.add(order);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching food orders for bookingId=" + bookingId);
            e.printStackTrace();
        }

        return orders;
    }

    /**
     * Get all food orders for a specific user.
     */
    public static List<FoodOrder> getOrdersByUser(int userId) {
        List<FoodOrder> orders = new ArrayList<>();
        String sql = "SELECT fo.*, fm.name AS food_name, fm.price, b.busName AS busName " +
                     "FROM food_orders fo " +
                     "JOIN food_menu fm ON fo.food_id = fm.id " +
                     "JOIN buses b ON fo.bus_id = b.busId " +
                     "WHERE fo.user_id = ? ORDER BY fo.order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FoodOrder order = mapResultSetToFoodOrder(rs);
                orders.add(order);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching food orders for userId=" + userId);
            e.printStackTrace();
        }

        return orders;
    }

    /**
     * Get all food orders for Admin panel.
     */
    public static List<FoodOrder> getAllFoodOrders() {
        List<FoodOrder> orders = new ArrayList<>();
        String sql = "SELECT fo.*, fm.name AS food_name, fm.price, b.busName AS busName, " +
                     "u.name AS customer_name, u.phone AS phone, u.email AS email, fo.order_date " +
                     "FROM food_orders fo " +
                     "JOIN food_menu fm ON fo.food_id = fm.id " +
                     "JOIN buses b ON fo.bus_id = b.busId " +
                     "JOIN users u ON fo.user_id = u.userId " +
                     "ORDER BY fo.order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                FoodOrder order = mapResultSetToFoodOrder(rs);

                // Customer details
                order.setCustomerName(rs.getString("customer_name"));
                order.setPhone(rs.getString("phone"));
                order.setEmail(rs.getString("email"));

                // Order date
                Date orderDate = rs.getDate("order_date");
                if (orderDate != null) order.setOrderDate(orderDate.toLocalDate());

                orders.add(order);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching all food orders for admin");
            e.printStackTrace();
        }

        return orders;
    }

    /**
     * Cancel a food order by order ID.
     */
    public static boolean cancelOrder(int orderId) {
        String sql = "DELETE FROM food_orders WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.err.println("❌ Error canceling food order orderId=" + orderId);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get total revenue from all food orders.
     */
    public static double getTotalFoodRevenue() {
        String sql = "SELECT SUM(fm.price * fo.quantity) AS total " +
                     "FROM food_orders fo " +
                     "JOIN food_menu fm ON fo.food_id = fm.id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (Exception e) {
            System.err.println("❌ Error calculating total food revenue");
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Helper method: maps a ResultSet row to a FoodOrder object.
     */
    private static FoodOrder mapResultSetToFoodOrder(ResultSet rs) throws SQLException {
        FoodOrder order = new FoodOrder();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setBusId(rs.getInt("bus_id"));
        order.setBusName(rs.getString("busName"));
        order.setFoodId(rs.getInt("food_id"));
        order.setFoodName(rs.getString("food_name"));
        order.setPrice(rs.getDouble("price"));
        order.setQuantity(rs.getInt("quantity"));
        order.setDeliveryStop(rs.getString("delivery_stop"));
        order.setBookingId(rs.getInt("booking_id"));
        return order;
    }
}
