package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.model.PricingTier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PricingDAO {
    public static List<PricingTier> getPricingByUserId(int userId) {
        List<PricingTier> tiers = new ArrayList<>();
        String sql = "SELECT id, title, description, price, image FROM user_pricing WHERE user_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                PricingTier tier = new PricingTier();
                tier.setTitle(rs.getString("title"));
                tier.setDescription(rs.getString("description"));

                tier.setPrice(rs.getDouble("price"));

                tier.setImage(rs.getBytes("image"));
                tier.setId(rs.getInt("id"));
                tiers.add(tier);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tiers;
    }
    public static void addPricing(
            int userId,
            String title,
            String description,
            double price,
            byte[] imagePath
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
            stmt.setBytes(5, imagePath);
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
