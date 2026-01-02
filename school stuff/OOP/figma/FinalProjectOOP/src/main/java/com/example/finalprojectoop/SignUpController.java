package com.example.finalprojectoop;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import static com.example.finalprojectoop.ValidationUtil.*;


public class SignUpController {
    @FXML
    private ImageView homeButton;
    @FXML
    private StackPane exitStack;
    ExitWindow exitWindow = new ExitWindow();

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField usernameField;
    @FXML private DatePicker birthPicker;
    @FXML private Button signUpButton;
    @FXML private PasswordField confirmPasswordField;

    @FXML private Text emailErrorText;
    @FXML private Text usernameErrorText;
    @FXML private Text passwordErrorText;
    @FXML private Text confirmPasswordErrorText;


    @FXML
    public void initialize() {
        // Change cursor to hand when hovering
        homeButton.setOnMouseEntered(e -> homeButton.setCursor(javafx.scene.Cursor.HAND));
        homeButton.setOnMouseExited(e -> homeButton.setCursor(javafx.scene.Cursor.DEFAULT));

        homeButton.setOnMouseClicked(e -> openHomePage());
        exitWindow.exitWindow(exitStack);

        signUpButton.setOnAction(e -> handleSignUp());
    }
    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            VBox signupRoot = loader.load();

            Stage stage = (Stage) homeButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(signupRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    private String hashPassword(String password) {
        return org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
    }

    private void handleSignUp() {



        String email = emailField.getText();
        String password = passwordField.getText();
        String username = usernameField.getText();
        LocalDate birthDate = birthPicker.getValue();

        // Reset states

        hideError(usernameErrorText);
        hideError(emailErrorText);
        hideError(passwordErrorText);
        hideError(confirmPasswordErrorText);

        boolean hasError = false;

        hasError |= isBlank(emailField);
        hasError |= isBlank(passwordField);
        hasError |= isBlank(usernameField);
        hasError |= isNull(birthPicker);
        hasError |= isBlank(confirmPasswordField);

        if (emailExists(email)) {
            setError(emailField);
            showError(emailErrorText, "This email already exists");
            hasError = true;

        }
        if (usernameExists(username)) {
            setError(usernameField);
            showError(usernameErrorText, "This username already exists");
            hasError = true;
        }
        if (!confirmPasswordField.getText().equals(password)) {
            setError(passwordField);
            setError(confirmPasswordField);
            showError(confirmPasswordErrorText, "Passwords do not match");
            hasError = true;
        }

        if (hasError) return;

        String sqlUser = """
        INSERT INTO users (email, username, password_hash, birth_date)
        VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, email);
            stmt.setString(2, username);
            stmt.setString(3, hashPassword(password)); // 🔐 hashed
            stmt.setDate(4, Date.valueOf(birthDate));

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) {
                userId = rs.getInt(1);
            } else {
                throw new SQLException("Failed to retrieve user ID!");
            }
            String defaultPfp = "default_pfp.png";
            String defaultBanner = "default_banner.png";
            String defaultHeadline = "Your headline here";

            String sqlProfile = """
             INSERT INTO user_profile (user_id, profile_pic, banner_pic, headline)
             VALUES (?, ?, ?, ?)
             """;

            try (PreparedStatement psProfile = conn.prepareStatement(sqlProfile)) {
                psProfile.setInt(1, userId);
                psProfile.setString(2, defaultPfp);
                psProfile.setString(3, defaultBanner);
                psProfile.setString(4, defaultHeadline);
                psProfile.executeUpdate();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login_page.fxml"));
            VBox signupRoot = loader.load();

            Stage stage = (Stage) homeButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(signupRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    private boolean emailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ? LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            return stmt.executeQuery().next();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    private boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            return stmt.executeQuery().next();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }




}
