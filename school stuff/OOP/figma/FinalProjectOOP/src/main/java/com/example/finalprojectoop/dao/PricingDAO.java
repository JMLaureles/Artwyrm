package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;

import java.sql.*;

public class PricingDAO {

    public static void addPricing(
            int userId,
            String title,
            String description,
            double price,
            String imagePath
    ) {
        String sql = """
            INSERT INTO user_pricing (user_id, title, description, price, image)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, title);
            stmt.setString(3, description);
            stmt.setDouble(4, price);
            stmt.setString(5, imagePath);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deletePricing(int pricingId) {
        String sql = "DELETE FROM user_pricing WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pricingId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
