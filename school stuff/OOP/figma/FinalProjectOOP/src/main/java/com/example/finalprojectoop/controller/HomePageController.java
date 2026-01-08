package com.example.finalprojectoop.controller;
import com.example.finalprojectoop.*;
import com.example.finalprojectoop.dao.UserProfileDAO;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Region;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class HomePageController {
    @FXML
    private StackPane exitStack;
    ExitWindow exitWindow = new ExitWindow();

    @FXML
    private Rectangle rect;
    @FXML private ImageView logo;
    @FXML private HBox menuBox;
    @FXML private VBox menuContent;
    @FXML
    private Button signupButton;
    @FXML private Button signinButton2;
    @FXML private Button loginButton;
    @FXML private Button loginButton2;
    @FXML private Button searchButton;

    @FXML private VBox visitorMenu;
    @FXML private VBox userMenu;
    @FXML private HBox user;
    @FXML private ButtonBar visitor;
    @FXML private Button logoutButton;
    @FXML private Button logout;
    @FXML private Button profileButton;

    @FXML private ImageView profilepic;

    @FXML private TextField searchField;
    @FXML private Button followingButton;
    //menu
    private boolean isPointerInsideLogo = false;

    //Scroll
    @FXML private ScrollPane mainScroll;    // fx:id in FXML
    @FXML private VBox contentVBox;         // fx:id in FXML

    // Config
    private final Duration ANIM_DURATION = Duration.millis(450);
    private final double SCROLL_THRESHOLD = 5.0; // ignore very small deltas (touchpad noise)

    private final List<Node> snapNodes = new ArrayList<>();
    private final List<Double> snapVValues = new ArrayList<>();
    private boolean animating = false;

    @FXML
    public void initialize() {
        //Session.getInstance().setUser("r", "r", 23);
        if (Session.getInstance().getUsername() != null){
            onLogIn();
        }
        else {
            onLogOut();
        }
        signupButton.setOnAction(e -> openSignupPage());
        signinButton2.setOnAction(e -> openSignupPage());
        loginButton.setOnAction(e -> openLoginPage());
        loginButton2.setOnAction(e -> openLoginPage());

        searchButton.setOnMouseEntered(e -> searchButton.setStyle("-fx-text-fill: #009DFF; -fx-background-color: #111318; -fx-background-radius: 20"));
        searchButton.setOnMouseExited(e -> searchButton.setStyle("-fx-text-fill: white; -fx-background-color: #111318; -fx-background-radius: 20"));

        searchButton.setOnAction(e -> {
            if (!searchField.getText().isEmpty()) {
                SearchQuery.getInstance().setSearchQuery(searchField.getText());
                openSearchResult();}});
        rect.setManaged(false); // IMPORTANT: rectangle no longer affects layout

        exitStack.widthProperty().addListener((obs, oldV, newV) ->
                rect.setWidth(newV.doubleValue()));

        exitStack.heightProperty().addListener((obs, oldV, newV) ->
                rect.setHeight(newV.doubleValue()));


        // collect nodes that have id "snap"
        collectSnapNodes();

        // compute their target vvalues once layout is ready
        contentVBox.heightProperty().addListener((obs, oldV, newV) -> computeTargets());
        mainScroll.viewportBoundsProperty().addListener((obs, oldV, newV) -> computeTargets());

        // do an initial compute (in case layout already measured)
        computeTargets();

        // filter scroll events
        mainScroll.addEventFilter(ScrollEvent.SCROLL, this::onScrollFiltered);

        // logo hover
        logo.setOnMouseEntered(e -> showMenu());
        logo.setOnMouseExited(e -> hideMenuIfNeeded());

        // menu hover -> use the VBox, not the HBox
        menuContent.setOnMouseEntered(e -> isPointerInsideLogo = true);
        menuContent.setOnMouseExited(e -> hideMenuIfNeeded());

        logoutButton.setOnAction(e ->  { Session.getInstance().clear(); openLoginPage();});
        logout.setOnAction(e ->  { Session.getInstance().clear(); openLoginPage();});

        profileButton.setOnAction(e ->  {
            RequestUser.getInstance().setUsername(Session.getInstance().getUsername());
            RequestUser.getInstance().setUserId(Session.getInstance().getId());
            openUserPage();});
        profilepic.setOnMouseEntered(e -> profilepic.setCursor(javafx.scene.Cursor.HAND));
        profilepic.setOnMouseExited(e -> profilepic.setCursor(Cursor.DEFAULT));
        profilepic.setOnMouseClicked(e -> {
            RequestUser.getInstance().setUsername(Session.getInstance().getUsername());
            RequestUser.getInstance().setUserId(Session.getInstance().getId());
            openUserPage();});
        followingButton.setOnAction(e ->  openFollowingPage());
        // Make sure the stack pane can receive key events
        exitWindow.exitWindow(exitStack);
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
    private void openSignupPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/signup_page.fxml"));
            VBox signupRoot = loader.load();

            Stage stage = (Stage) signupButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(signupRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm());
            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    private void openFollowingPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/following_page.fxml"));
            VBox signupRoot = loader.load();

            Stage stage = (Stage) signupButton.getScene().getWindow();

            // IMPORTANT: Keep the current stage size
            Scene scene = new Scene(signupRoot, stage.getWidth(), stage.getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm());
            stage.setScene(scene);

            // Reapply maximize layout
            stage.setMaximized(true);

            stage.show();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void openLoginPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/login_page.fxml"));
            VBox loginRoot = loader.load();

            Stage stage = (Stage) signupButton.getScene().getWindow();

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
    private void openUserPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/user_page.fxml"));
            StackPane loginRoot = loader.load();

            Stage stage = (Stage) signupButton.getScene().getWindow();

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


    private void showMenu() {
        isPointerInsideLogo = true;
        menuBox.setVisible(true);

        FadeTransition ft = new FadeTransition(Duration.millis(150), menuBox);
        ft.setToValue(1);
        ft.play();
    }

    private void hideMenuIfNeeded() {
        isPointerInsideLogo = false;

        // small delay prevents flicker
        PauseTransition delay = new PauseTransition(Duration.millis(120));
        delay.setOnFinished(ev -> {
            if (!isPointerInsideLogo) {
                FadeTransition ft = new FadeTransition(Duration.millis(150), menuBox);
                ft.setToValue(0);
                ft.setOnFinished(f -> menuBox.setVisible(false));
                ft.play();
            }
        });
        delay.play();
    }

    private void collectSnapNodes() {
        // Clear in case of re-init
        snapNodes.clear();

        // Walk direct children (and grandchildren) to find nodes with id "snap"
        // This assumes you used id="snap" as in your FXML. If you used fx:id, change to check getId()==null check etc.
        for (Node child : contentVBox.getChildren()) {
            findSnapRecursively(child);
        }

        // Sort by vertical position to ensure order top-to-bottom
        snapNodes.sort(Comparator.comparingDouble(this::getNodeYInContent));
    }

    private void findSnapRecursively(Node node) {
        if ("snap".equals(node.getId())) {
            snapNodes.add(node);
        }
        if (node instanceof Region) {
            Region r = (Region) node;
            if (r.getChildrenUnmodifiable() != null) {
                for (Node child : r.getChildrenUnmodifiable()) {
                    findSnapRecursively(child);
                }
            }
        } else if (node instanceof VBox) { // additional safety
            for (Node child : ((VBox) node).getChildren()) findSnapRecursively(child);
        } else {
            // some nodes (StackPane/HBox/AnchorPane) might be Region too; above covers Region's children
        }
    }

    private void computeTargets() {
        snapVValues.clear();
        double contentHeight = contentVBox.getHeight();
        double viewportH = mainScroll.getViewportBounds().getHeight();

        if (contentHeight <= 0 || viewportH <= 0 || snapNodes.isEmpty()) return;

        for (Node n : snapNodes) {
            double nodeY = getNodeYInContent(n);
            // compute vvalue that will position nodeY at top of viewport:
            // v = nodeY / (contentHeight - viewportH)
            double denom = Math.max(1.0, contentHeight - viewportH);
            double v = nodeY / denom;
            v = clamp(v, 0.0, 1.0);
            snapVValues.add(v);
        }
    }

    // Helper: get Y offset of node relative to contentVBox top
    private double getNodeYInContent(Node node) {
        double y = node.getLayoutY();
        Node parent = node.getParent();
        while (parent != null && parent != contentVBox) {
            y += parent.getLayoutY();
            parent = parent.getParent();
        }
        return y;
    }

    private void onScrollFiltered(ScrollEvent event) {
        // ignore small noise (touchpad micro-movements)
        if (Math.abs(event.getDeltaY()) < SCROLL_THRESHOLD) {
            return;   // DO NOT consume
        }


        if (animating) {
            event.consume();
            return;
        }

        if (snapVValues.isEmpty()) {
            // nothing to snap to
            return;
        }

        double delta = event.getDeltaY(); // positive = scroll up, negative = scroll down (typical)
        int currentIndex = nearestIndexTo(mainScroll.getVvalue());
        int targetIndex = currentIndex;

        if (delta < 0) {
            // scrolling down -> go to next
            targetIndex = Math.min(snapVValues.size() - 1, currentIndex + 1);
        } else {
            // scrolling up -> previous
            targetIndex = Math.max(0, currentIndex - 1);
        }

        // if already at target, don't animate; let event pass
        // Only consume if animation was triggered
// otherwise let ScrollPane process the event normally
        if (targetIndex != currentIndex) {
            double targetV = snapVValues.get(targetIndex);
            animateTo(targetV);
            event.consume();
        }

    }

    private int nearestIndexTo(double v) {
        int nearest = 0;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < snapVValues.size(); i++) {
            double d = Math.abs(snapVValues.get(i) - v);
            if (d < bestDist) {
                bestDist = d;
                nearest = i;
            }
        }
        return nearest;
    }

    private void animateTo(double targetV) {
        animating = true;
        KeyValue kv = new KeyValue(mainScroll.vvalueProperty(), targetV, Interpolator.EASE_BOTH);
        KeyFrame kf = new KeyFrame(ANIM_DURATION, kv);
        Timeline tl = new Timeline(kf);
        tl.setOnFinished(e -> animating = false);
        tl.play();
    }

    private static double clamp(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private void onLogIn(){
        visitorMenu.setVisible(false);
        visitor.setVisible(false);

        user.setVisible(true);
        userMenu.setVisible(true);
        setPfp();
    }

    private void onLogOut(){
        visitorMenu.setVisible(true);
        visitor.setVisible(true);

        user.setVisible(false);
        userMenu.setVisible(false);
    }
    private void setPfp() {
        int userId = Session.getInstance().getId();

        // 1. Create instance of DAO
        UserProfileDAO profileDAO = new UserProfileDAO();

        // 2. Fetch data from DAO
        byte[] imageBytes = profileDAO.getProfilePic(userId);

        // 3. Handle UI Logic (Default vs DB image)
        if (imageBytes != null) {
            profilepic.setImage(new Image(new ByteArrayInputStream(imageBytes)));
        } else {
            profilepic.setImage(new Image(getClass().getResourceAsStream("/images/default_profile.png")));
        }
    }




}