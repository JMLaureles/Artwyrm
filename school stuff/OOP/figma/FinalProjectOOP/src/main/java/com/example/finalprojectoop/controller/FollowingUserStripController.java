package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.model.User;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

import java.io.ByteArrayInputStream;

public class FollowingUserStripController {
    @FXML
    private ImageView banner;
    @FXML private ImageView pfp;
    @FXML private Label username;
    @FXML private Pane gradientOverlay;

    public void setData(User user) {
        username.setText(user.getUsername());

        // Set Profile Picture
        if (user.getProfile().getProfilePic() != null) {
            pfp.setImage(new Image(new ByteArrayInputStream(user.getProfile().getProfilePic())));

        }

        // Set Banner
        if (user.getProfile().getBannerPic() != null) {
            banner.setImage(new Image(new ByteArrayInputStream(user.getProfile().getBannerPic())));

            applyCenterCrop(banner, 720, 100, 20);
            applyLeftGradient(gradientOverlay, 720, 100, 10);

        }
    }
    private void applyLeftGradient(Pane overlay, double width, double height, double radius) {
        // Define a gradient from Solid Black (left) to Transparent (right)
        String gradient = "linear-gradient(to right, " +
                "rgba(0, 0, 0, 0.8) 0%, " +    // Deep black at the start
                "rgba(0, 0, 0, 0.6) 40%, " +   // Fading out
                "transparent 100%)";           // Completely clear by the end

        overlay.setStyle("-fx-background-color: " + gradient + "; " +
                "-fx-background-radius: " + radius + ";");

        // Ensure the overlay matches the banner size exactly
        overlay.setMaxWidth(width);
        overlay.setPrefWidth(width);
        overlay.setMaxHeight(height);
        overlay.setPrefHeight(height);
    }
    private void applyCenterCrop(ImageView imageView, double width, double height, double radius) {
        // 1. Force the ImageView to the desired uniform size
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(false); // We handle ratio via Viewport

        if (imageView.getImage() != null) {
            Image img = imageView.getImage();
            double imgW = img.getWidth();
            double imgH = img.getHeight();

            // 2. Calculate the aspect ratios
            double targetRatio = width / height;
            double sourceRatio = imgW / imgH;

            double cropW, cropH, cropX, cropY;

            if (sourceRatio > targetRatio) {
                // Image is wider than target: Crop the sides
                cropH = imgH;
                cropW = imgH * targetRatio;
                cropY = 0;
                cropX = (imgW - cropW) / 2;
            } else {
                // Image is taller than target: Crop the top/bottom
                cropW = imgW;
                cropH = imgW / targetRatio;
                cropX = 0;
                cropY = (imgH - cropH) / 2;
            }

            // 3. Set the "window" into the source image
            imageView.setViewport(new Rectangle2D(cropX, cropY, cropW, cropH));
        }

        // 4. Apply the rounded corners clip
        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(radius);
        clip.setArcHeight(radius);
        imageView.setClip(clip);
    }
}
