package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;

import java.sql.*;

public class LinkDAO {

    public static void addLink(int userId, String label, String url) {
        String sql = """
            INSERT INTO user_links (user_id, label, url)
            VALUES (?, ?, ?)
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, label);
            stmt.setString(3, url);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteLink(int linkId) {
        String sql = "DELETE FROM user_links WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, linkId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
