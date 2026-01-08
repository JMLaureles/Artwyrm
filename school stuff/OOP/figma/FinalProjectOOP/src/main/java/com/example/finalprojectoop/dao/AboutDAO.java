package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;

import java.sql.*;

public class AboutDAO {

    public static void insertAbout(int userId, String location, String description) {
        String sql = """
            INSERT INTO user_about (user_id, location, description)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                location = VALUES(location),
                description = VALUES(description)
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, location);
            stmt.setString(3, description);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static String getLocation(int userId) {
        String sql = "SELECT location FROM user_about WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("location");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ""; // Return empty string if not found
    }

    // New: Get Description only
    public static String getDescription(int userId) {
        String sql = "SELECT description FROM user_about WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("description");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ""; // Return empty string if not found
    }
}
