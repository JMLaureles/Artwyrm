package com.example.finalprojectoop;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

import java.io.IOException;

public class SignUpController {
    @FXML
    private ImageView homeButton;
    @FXML
    private StackPane stack;
    ExitWindow exitWindow = new ExitWindow();
    @FXML
    public void initialize() {
        // Change cursor to hand when hovering
        homeButton.setOnMouseEntered(e -> homeButton.setCursor(javafx.scene.Cursor.HAND));
        homeButton.setOnMouseExited(e -> homeButton.setCursor(javafx.scene.Cursor.DEFAULT));

        homeButton.setOnMouseClicked(e -> openHomePage());
        exitWindow.exitWindow(stack);
    }
    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            VBox signupRoot = loader.load();

            Stage stage = (Stage) homeButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(signupRoot, stage.getWidth(), stage.getHeight());

            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
