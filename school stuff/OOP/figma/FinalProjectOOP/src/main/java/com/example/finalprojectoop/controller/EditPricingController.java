package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.PopupManager;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.dao.PricingDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;

public class EditPricingController {
    @FXML private TextField titleField, priceField;
    @FXML private TextArea descriptionField;
    @FXML private Label fileNameLabel;

    private File selectedImageFile;
    private PopupManager popupManager;
    public void setPopupManager(PopupManager manager) {
        this.popupManager = manager;
    }
    @FXML
    private void handleImageUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        selectedImageFile = fileChooser.showOpenDialog(null);

        if (selectedImageFile != null) {
            fileNameLabel.setText("Selected: " + selectedImageFile.getName());
        }
    }

    @FXML
    private void handleDatabaseUpload() {
        try {
            // 1. Validate Input
            String title = titleField.getText();
            String description = descriptionField.getText();
            double price = Double.parseDouble(priceField.getText());

            // 2. Handle Image to Byte Conversion
            byte[] imageBytes = null;
            if (selectedImageFile != null) {
                imageBytes = Files.readAllBytes(selectedImageFile.toPath());
            }

            // 3. Call your DAO
            // Replace '1' with your actual logged-in User ID session variable
            PricingDAO.addPricing(Session.getInstance().getId(), title, description, price, imageBytes);

            // 4. Success Feedback
            showInfo("Success", "Pricing card saved to database!");
            handleCancel();

        } catch (NumberFormatException e) {
            showError("Input Error", "Please enter a valid decimal number for the price.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("System Error", "Could not save pricing: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        if (popupManager != null) {
            popupManager.close();
        }
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}