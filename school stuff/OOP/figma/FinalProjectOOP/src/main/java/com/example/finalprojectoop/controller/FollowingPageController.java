package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.RequestUser;
import com.example.finalprojectoop.SearchQuery;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.dao.FollowingDAO;
import com.example.finalprojectoop.model.User;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FollowingPageController {
    @FXML ImageView logo;
    @FXML VBox followingUsersContainer;
    @FXML
    TextField searchField;
    @FXML
    Button searchButton;

    List<User> followingList = new ArrayList<>();

    @FXML
    private void initialize(){
        logo.setOnMouseClicked(e-> openHomePage());
        int myId = Session.getInstance().getId();

        // 2. Fetch the following list from the Database
        followingList = FollowingDAO.getFollowing(myId);

        // 3. Render them to the VBox
        displayResults();

        searchButton.setOnAction(e -> {
            if (!searchField.getText().isEmpty()) {
            SearchQuery.getInstance().setSearchQuery(searchField.getText());
            openSearchResult();}});
    }
    private void displayResults() {
        followingUsersContainer.getChildren().clear();
        if (followingList.isEmpty()) {
            Label note = new Label("You aren't following anyone yet!");
            note.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
            followingUsersContainer.getChildren().add(note);
            return;
        }
        for (User user : followingList) {
            createSearchResultCard(user);
        }
    }
    private void createSearchResultCard(User user) {
        try {
            // 1. Load the FXML for the card
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/following_user_strip.fxml"));
            StackPane strip = loader.load();

            // 2. Access the controller to set the data
            FollowingUserStripController controller = loader.getController();
            controller.setData(user);

            strip.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), strip);
                st.setToX(1.08); st.setToY(1.08);
                st.play();
            });
            strip.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), strip);
                st.setToX(1.0); st.setToY(1.0);
                st.play();
            });
            // 3. Add clicking logic to open their profile
            strip.setOnMouseClicked(e -> {
                RequestUser.getInstance().setUsername(user.getUsername());
                RequestUser.getInstance().setUserId(user.getUserId());
                openUserPage();});
            strip.setCursor(javafx.scene.Cursor.HAND);

            // 4. Add the card to the FlowPane
            followingUsersContainer.getChildren().add(strip);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    private void openSearchResult(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/search_results.fxml"));
            VBox searchRoot = loader.load();

            Stage stage = (Stage) searchButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(searchRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm());
            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    private void openUserPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/user_page.fxml"));
            StackPane loginRoot = loader.load();

            Stage stage = (Stage) logo.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(loginRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm());

            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/home_page.fxml"));
            Parent root = loader.load();

            Scene scene = logo.getScene(); // get the existing scene
            scene.setRoot(root);                 // swap the root
            scene.getStylesheets().add(
                    getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm()
            ); // add your CSS

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
