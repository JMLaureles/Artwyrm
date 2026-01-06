package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.ExitWindow;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.ValidationUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import javafx.scene.image.ImageView;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static com.example.finalprojectoop.ValidationUtil.*;

public class LogInController {
    @FXML
    private ImageView homeButton;
    @FXML
    private StackPane exitStack;
    ExitWindow exitWindow = new ExitWindow();
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Text emailErrorText;
    @FXML private Text passwordErrorText;
    @FXML private Text loginErrorText;

    @FXML
    public void initialize() {
        // Change cursor to hand when hovering
        homeButton.setOnMouseEntered(e -> homeButton.setCursor(javafx.scene.Cursor.HAND));
        homeButton.setOnMouseExited(e -> homeButton.setCursor(javafx.scene.Cursor.DEFAULT));

        homeButton.setOnMouseClicked(e -> openHomePage());
        exitWindow.exitWindow(exitStack);

        loginButton.setOnAction(e -> handleLogin());
    }


    @FXML
    private void handleLogin() {
        String inputEmail = emailField.getText();
        String inputPassword = passwordField.getText();

        // Reset error
        hideError(loginErrorText);

        // Blank check
        boolean hasError = false;
        hasError |= ValidationUtil.isBlank(emailField);
        hasError |= ValidationUtil.isBlank(passwordField);

        if (hasError) return;

        // DB login check
        if (loginSuccessful(inputEmail, inputPassword)) {
            openHomePage();
        } else {
            showError(loginErrorText, "Invalid email or password");
            ValidationUtil.setError(emailField);
            ValidationUtil.setError(passwordField);
        }
    }


    private boolean loginSuccessful(String email, String password) {
        String sql = "SELECT username, password_hash, id FROM users WHERE email = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            var rs = stmt.executeQuery();

            if (rs.next()) {
                // User exists, check password hash
                String storedHash = rs.getString("password_hash");
                if (org.mindrot.jbcrypt.BCrypt.checkpw(password, storedHash)) {
                    // Password matches → store user in session
                    String username = rs.getString("username");
                    int id = rs.getInt("id");
                    Session.getInstance().setUser(username, email, id);
                    return true;
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return false; // email not found or password incorrect
    }


    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/hello-view.fxml"));
            Parent root = loader.load();

            Scene scene = homeButton.getScene(); // get the existing scene
            scene.setRoot(root);                 // swap the root
            scene.getStylesheets().add(
                    getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm()
            ); // add your CSS

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
