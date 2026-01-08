package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.RequestUser;
import com.example.finalprojectoop.SearchQuery;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.dao.usersDAO;
import com.example.finalprojectoop.model.User;
import com.example.finalprojectoop.model.UserProfile;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SearchResultsController {
    List<User> foundUsers = new ArrayList<>();
    String searchQuery = SearchQuery.getInstance().getSearchQuery();

    @FXML FlowPane resultList;
    @FXML Label searchResultFor;
    @FXML
    ImageView logo;
    @FXML
    TextField searchField;
    @FXML
    Button searchButton;

    @FXML
    private void initialize (){
        if (searchQuery != null && !searchQuery.isEmpty()) {
            // Fetch the aggregated User objects
            searchResultFor.setText("Search results for " + searchQuery);
            foundUsers = usersDAO.searchUsers(searchQuery);
            displayResults();
        }

        logo.setOnMouseClicked(e-> openHomePage());

        searchButton.setOnAction(e -> {
            if (!searchField.getText().isEmpty()) {
                SearchQuery.getInstance().setSearchQuery(searchField.getText());
                openSearchResult();}});
    }

    private void displayResults() {
        resultList.getChildren().clear();

        for (User user : foundUsers) {
            createSearchResultCard(user);
        }
    }
    private void createSearchResultCard(User user) {
        try {
            // 1. Load the FXML for the card
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/userProfileCard.fxml"));
            VBox card = loader.load();

            // 2. Access the controller to set the data
            UserProfileCardController controller = loader.getController();
            controller.setData(user);

            card.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
                st.setToX(1.08); st.setToY(1.08);
                st.play();
            });
            card.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
                st.setToX(1.0); st.setToY(1.0);
                st.play();
            });
            // 3. Add clicking logic to open their profile
            card.setOnMouseClicked(e -> {
                RequestUser.getInstance().setUsername(user.getUsername());
                RequestUser.getInstance().setUserId(user.getUserId());
                openUserPage();});
            card.setCursor(javafx.scene.Cursor.HAND);

            // 4. Add the card to the FlowPane
            resultList.getChildren().add(card);

        } catch (IOException e) {
            e.printStackTrace();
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

}

