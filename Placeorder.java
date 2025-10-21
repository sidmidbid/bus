public static boolean PlaceOrder(
        int userId,
        int bookingId,
        int busId,
        int foodId,
        int quantity,
        String deliveryStop,
        LocalTime deliveryTime) {

    String sql = "INSERT INTO food_orders " +
                 "(user_id, booking_id, bus_id, food_id, quantity, delivery_stop, delivery_time) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setInt(2, bookingId);
        ps.setInt(3, busId);
        ps.setInt(4, foodId);
        ps.setInt(5, quantity);
        ps.setString(6, deliveryStop);
        ps.setTime(7, deliveryTime != null ? Time.valueOf(deliveryTime) : null);

        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
