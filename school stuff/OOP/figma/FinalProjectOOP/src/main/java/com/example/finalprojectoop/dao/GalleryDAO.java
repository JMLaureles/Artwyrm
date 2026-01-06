package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GalleryDAO {

    // Save image as raw bytes (MEDIUMBLOB)
    public boolean uploadImage(int userId, byte[] imageBytes) {
        String sql = "INSERT INTO user_gallery (user_id, image) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setBytes(2, imageBytes); // This sends the raw data to the BLOB column

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Fetch images as a list of byte arrays
    public List<byte[]> getImagesByUserId(int userId) {
        List<byte[]> images = new ArrayList<>();
        String sql = "SELECT image FROM user_gallery WHERE user_id = ? ORDER BY uploaded_at DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                images.add(rs.getBytes("image"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return images;
    }
}