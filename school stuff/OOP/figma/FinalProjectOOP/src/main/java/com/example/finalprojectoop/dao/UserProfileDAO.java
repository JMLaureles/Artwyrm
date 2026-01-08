package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.model.User;
import com.example.finalprojectoop.model.UserProfile;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserProfileDAO {

    // Create default profile (used after signup)
    public static void createProfile(int userId) throws SQLException {

        byte[] defaultPfp = loadResourceImage("/com/example/finalprojectoop/images/profile/default_pfp.png"
        );
        byte[] defaultBanner = loadResourceImage("/com/example/finalprojectoop/images/profile/default_banner.png"
        );
        String defaultHeadline = "Your headline here";
        System.out.println(
                UserProfileDAO.class.getResource("/com/example/finalprojectoop/images/profile/default_banner.png")
        );

        String sqlProfile = """
        INSERT INTO user_profile (user_id, profile_pic, banner_pic, headline)
        VALUES (?, ?, ?, ?)
    """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlProfile)) {

            ps.setInt(1, userId);
            ps.setBytes(2, defaultPfp);
            ps.setBytes(3, defaultBanner);
            ps.setString(4, defaultHeadline);

            ps.executeUpdate();
        }
    }

    private static byte[] loadResourceImage(String path) throws SQLException {
        try (InputStream is = UserProfileDAO.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new SQLException("Resource not found: " + path);
            }
            return is.readAllBytes();
        } catch (Exception e) {
            throw new SQLException("Failed to load image: " + path, e);
        }
    }

    public UserProfile getUserProfile(int userId) {
        String sql = """
        SELECT p.profile_pic, p.banner_pic, p.headline 
        FROM users u 
        JOIN user_profile p ON u.id = p.user_id 
        WHERE u.id = ?
    """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    UserProfile profile = new UserProfile();
                    profile.setHeadline(rs.getString("headline"));

                    // Read blobs into byte arrays
                    profile.setProfilePic(rs.getBytes("profile_pic"));
                    profile.setBannerPic(rs.getBytes("banner_pic"));

                    return profile;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public byte[] getProfilePic(int userId) {
        String sql = "SELECT profile_pic FROM user_profile WHERE user_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getBytes("profile_pic");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    // Update profile picture
    public static void updateProfilePic(int userId, String profilePic) throws SQLException {
        String sql = """
            UPDATE user_profile
            SET profile_pic = ?, updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, profilePic);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    // Update banner
    public static void updateBannerPic(int userId, String bannerPic) throws SQLException {
        String sql = """
            UPDATE user_profile
            SET banner_pic = ?, updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bannerPic);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    // Update headline
    public static void updateHeadline(int userId, String headline) throws SQLException {
        String sql = """
            UPDATE user_profile
            SET headline = ?, updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, headline);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
}
