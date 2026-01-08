package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.model.User;
import com.example.finalprojectoop.model.UserProfile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FollowingDAO {

    // Add a follow relationship
    public static void follow(int followerId, int followedId) {
        if (followerId == followedId) return; // Can't follow yourself

        String sql = "INSERT IGNORE INTO followers (follower_id, followed_id) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, followerId);
            stmt.setInt(2, followedId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Remove a follow relationship
    public static void unfollow(int followerId, int followedId) {
        String sql = "DELETE FROM followers WHERE follower_id = ? AND followed_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, followerId);
            stmt.setInt(2, followedId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check if a relationship exists (to toggle button text)
    public static boolean isFollowing(int followerId, int followedId) {
        String sql = "SELECT 1 FROM followers WHERE follower_id = ? AND followed_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, followerId);
            stmt.setInt(2, followedId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Count followers for a specific user
    public static int getFollowerCount(int userId) {
        String sql = "SELECT COUNT(*) FROM followers WHERE followed_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public static List<User> getFollowing(int currentUserId) {
        List<User> following = new ArrayList<>();
        String sql = """
        SELECT u.id, u.username, p.headline, p.profile_pic, p.banner_pic
        FROM followers f
        JOIN users u ON f.followed_id = u.id
        JOIN user_profile p ON u.id = p.user_id
        WHERE f.follower_id = ?
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));

                UserProfile profile = new UserProfile();
                profile.setHeadline(rs.getString("headline"));
                profile.setProfilePic(rs.getBytes("profile_pic"));
                profile.setBannerPic(rs.getBytes("banner_pic"));

                user.setProfile(profile);
                following.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return following;
    }

}