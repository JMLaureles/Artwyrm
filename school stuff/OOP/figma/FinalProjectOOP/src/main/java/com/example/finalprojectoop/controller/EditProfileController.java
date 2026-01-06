package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.PopupManager;
import com.example.finalprojectoop.RequestUser;
import com.example.finalprojectoop.ValidationUtil;
import com.example.finalprojectoop.dao.UserProfileDAO;
import com.example.finalprojectoop.model.UserProfile;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;


public class EditProfileController extends UserPageController {
    @FXML ImageView pfpPreview;
    @FXML ImageView bannerPreview;
    @FXML TextField headlineField;

    private java.io.File selectedPfpFile;
    private java.io.File selectedBannerFile;
    private PopupManager popupManager;

    public void setPopupManager(PopupManager manager) {
        this.popupManager = manager;
    }

    public void initialize(){
        setupUser();
    }

    @FXML
    private void changePfp() {
        java.io.File file = openFileChooser("Select Profile Picture");
        if (file != null) {
            long maxSizeBytes = 16 * 1024 * 1024; // 16MB

            if (file.length() > maxSizeBytes) {
                // Call your new custom utility!
                ValidationUtil.showPopUpError("File Too Large", "The image exceeds 16MB. Please upload a smaller file.");
                return;
            }

            selectedPfpFile = file;
            pfpPreview.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    private void changeBanner() {
        java.io.File file = openFileChooser("Select Banner Image");
        if (file != null) {
            long maxSizeBytes = 16 * 1024 * 1024; // 16MB

            if (file.length() > maxSizeBytes) {
                // Call your new custom utility!
                ValidationUtil.showPopUpError("File Too Large", "The image exceeds 16MB. Please upload a smaller file.");
                return;
            }

            selectedBannerFile = file;
            bannerPreview.setImage(new Image(file.toURI().toString()));
        }
    }
    @FXML private void updateHeadline() {}
/*
    @FXML
    private void save() {
        String sql = "UPDATE user_profile SET profile_pic = COALESCE(?, profile_pic), " +
                "banner_pic = COALESCE(?, banner_pic), headline = ? WHERE user_id = ?";

        // Correct Try-With-Resources syntax (no semicolon after the second resource)
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Handle PFP: If no new file selected, send NULL so COALESCE keeps the old one
            if (selectedPfpFile != null) {
                pstmt.setBinaryStream(1, new java.io.FileInputStream(selectedPfpFile));
            } else {
                pstmt.setNull(1, java.sql.Types.BLOB);
            }

            // Handle Banner: Same logic as PFP
            if (selectedBannerFile != null) {
                pstmt.setBinaryStream(2, new java.io.FileInputStream(selectedBannerFile));
            } else {
                pstmt.setNull(2, java.sql.Types.BLOB);
            }

            pstmt.setString(3, headlineField.getText());
            pstmt.setInt(4, RequestUser.getInstance().getUserId());

            pstmt.executeUpdate();
            System.out.println("Profile updated successfully!");

            close(); // Close the popup after successful save

        } catch (Exception e) {
            System.err.println("Error saving profile: " + e.getMessage());
            e.printStackTrace();
        }
    }*/
    @FXML
private void save() {
        int userId = RequestUser.getInstance().getUserId();

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false); // Start a transaction

            // Update PFP
            if (selectedPfpFile != null) {
                String sqlPfp = "UPDATE user_profile SET profile_pic = ? WHERE user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlPfp)) {
                    ps.setBytes(1, java.nio.file.Files.readAllBytes(selectedPfpFile.toPath()));
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
            }

            // Update Banner
            if (selectedBannerFile != null) {
                String sqlBanner = "UPDATE user_profile SET banner_pic = ? WHERE user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlBanner)) {
                    ps.setBytes(1, java.nio.file.Files.readAllBytes(selectedBannerFile.toPath()));
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
            }

            // Update Headline
            String sqlHeadline = "UPDATE user_profile SET headline = ? WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlHeadline)) {
                ps.setString(1, headlineField.getText());
                ps.setInt(2, userId);
                ps.executeUpdate();
            }

            conn.commit(); // Save everything
            close();

        } catch (Exception e) {
            // if anything fails, roll back
            e.printStackTrace();
        }
}
    @FXML private void close() {
        if (popupManager != null) {
            popupManager.close();
        }
    }

    private java.io.File openFileChooser(String title) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        // Get the current stage to anchor the dialog
        Stage stage = (Stage) pfpPreview.getScene().getWindow();
        return fileChooser.showOpenDialog(stage);
    }

    private void setupUser() {

        int userId = RequestUser.getInstance().getUserId();
        UserProfileDAO profileDAO = new UserProfileDAO();
        UserProfile profile = profileDAO.getUserProfile(userId);

        if (profile != null) {
            headlineField.setText(profile.getHeadline());

            // Handle Profile Picture
            if (profile.getProfilePic() != null) {
                pfpPreview.setImage(new Image(new ByteArrayInputStream(profile.getProfilePic())));
            } else {
                pfpPreview.setImage(new Image("/images/default_profile.png"));
            }

            // Handle Banner
            if (profile.getBannerPic() != null) {
                bannerPreview.setImage(new Image(new ByteArrayInputStream(profile.getBannerPic())));
            }
        }
    }

}
