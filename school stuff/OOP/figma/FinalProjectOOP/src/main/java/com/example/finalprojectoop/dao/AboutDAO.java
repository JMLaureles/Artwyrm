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
}
