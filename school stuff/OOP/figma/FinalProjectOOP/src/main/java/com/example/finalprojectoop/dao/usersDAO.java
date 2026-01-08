package com.example.finalprojectoop.dao;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.model.User;
import com.example.finalprojectoop.model.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class usersDAO {
    public static List<User> searchUsers(String query) {
        List<User> results = new ArrayList<>();

        // Joining 'users' (u) and 'user_profile' (p)
        String sql = """
            SELECT u.id, u.username, p.profile_pic, p.banner_pic, p.headline 
            FROM users u 
            JOIN user_profile p ON u.id = p.user_id 
            WHERE u.username LIKE ? OR p.headline LIKE ?
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // 1. Create the Main User object
                    User user = new User();
                    user.setUserId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    // Note: Ensure your User model has a setUsername method,
                    // or handle the username display via the Profile.

                    // 2. Create and populate the nested UserProfile object
                    UserProfile profile = new UserProfile();
                    profile.setHeadline(rs.getString("headline"));
                    profile.setProfilePic(rs.getBytes("profile_pic"));
                    profile.setBannerPic(rs.getBytes("banner_pic"));

                    // 3. Link them together
                    user.setProfile(profile);

                    results.add(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
}

