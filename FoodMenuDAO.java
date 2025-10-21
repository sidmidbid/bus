package dao;

import model.FoodItem;
import java.sql.*;
import java.util.*;

public class FoodMenuDAO {

    /**
     * Fetch all food items from the food_menu table
     * @return List of FoodItem objects
     */
    public static List<FoodItem> getAllFoodItems() {
        List<FoodItem> menu = new ArrayList<>();
        String sql = "SELECT id, name, category, price FROM food_menu"; // includes category

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                FoodItem f = new FoodItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price")
                );
                menu.add(f);
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching food menu:");
            e.printStackTrace();
        }

        return menu;
    }

    /**
     * Fetch a single food item by its ID
     * @param foodId ID of the food item
     * @return FoodItem object if found, null otherwise
     */
    public static FoodItem getFoodById(int foodId) {
        String sql = "SELECT id, name, category, price FROM food_menu WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, foodId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new FoodItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price")
                );
            }

        } catch (Exception e) {
            System.err.println("❌ Error fetching food item by ID: " + foodId);
            e.printStackTrace();
        }

        return null;
    }
}
