package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;

import java.sql.*;

public class GalleryDAO {

    public static void addImage(int userId, String imagePath) {
        String sql = """
            INSERT INTO user_gallery (user_id, image)
            VALUES (?, ?)
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, imagePath);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteImage(int imageId) {
        String sql = "DELETE FROM user_gallery WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, imageId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
