package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.*;
import com.example.finalprojectoop.dao.AboutDAO;
import com.example.finalprojectoop.dao.FollowingDAO;
import com.example.finalprojectoop.dao.GalleryDAO;
import com.example.finalprojectoop.dao.PricingDAO;
import com.example.finalprojectoop.model.PricingTier;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.layout.StackPane;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserPageController {
    @FXML private StackPane exitStack;
    ExitWindow exitWindow = new ExitWindow();

    @FXML ImageView banner;
    @FXML VBox parent;
    @FXML ImageView profilepic;
    @FXML StackPane stackProfile;
    @FXML HBox hboxProfile;
    @FXML Label usernameLabel;
    @FXML Text headline;
    @FXML VBox vboxInsideHBox;

    @FXML
    private ImageView mainShowcase;@FXML
    private StackPane mainShowcaseContainer; // or VBox/HBox
    @FXML private FlowPane gallery;

    @FXML private Button btnPrev;
    @FXML private Button btnNext;
    @FXML private Rectangle rect;
    @FXML private StackPane stack;

    @FXML private StackPane rootStack;
    @FXML private StackPane popupHost;
    @FXML private Rectangle overlay;

    @FXML private ImageView logo;
    @FXML private Button followButton;

    @FXML private Region bannerOverlay;
    @FXML private Pane bannerClipPane;

    @FXML private ButtonBar viewLogout;
    @FXML private HBox viewOwner;
    @FXML private HBox viewViewer;
    @FXML private ImageView addGallery;

    @FXML private TabPane tabPane;

    @FXML private TextField searchField;
    @FXML private Button searchButton;

    @FXML private Button editAbout;
    @FXML private Label aboutUserLabel;
    @FXML private Label locationLabel;
    @FXML private Text userDescription;

    private PopupManager popupManager;

    private ImageView glowImage;

    private final List<ImageView> slideshowImages = new ArrayList<>();
    private int currentSlide = 0;

    private boolean setGalleryHeight = true;
    @FXML
    private VBox pricingLayout; // Add this in your Pricing tab to contain cards

    public void initialize() {

        System.out.println(RequestUser.getInstance().getUsername());

        if (Session.getInstance().getUsername() != null) {
            if (Session.getInstance().getUsername().equals(RequestUser.getInstance().getUsername())) {
                onLoginOwner();

            }
            else {
                onLoginVisitor();
            }
        }
        else{
            onLogout();
        }
        setupUser();
        loadGallery(RequestUser.getInstance().getUserId());
        imageGlow();


        if (setGalleryHeight) {// 1. Get the VBox inside the first tab
            Node galleryContent = tabPane.getTabs().get(0).getContent();

            if (galleryContent instanceof Region) {
                Region contentRegion = (Region) galleryContent;

                // Use a binding instead of a listener.
                // This tells the TabPane: "Always be exactly as tall as your internal VBox + 50px"
                tabPane.prefHeightProperty().bind(contentRegion.heightProperty().add(50));

                // Crucial: Tell the TabPane not to try and grow beyond its preferred height
                tabPane.setMaxHeight(Region.USE_PREF_SIZE);
                tabPane.setMinHeight(Region.USE_PREF_SIZE);
            }
            setGalleryHeight = false;
        }

        ScrollPane sp = (ScrollPane) exitStack.getChildren().get(0);
        sp.setVvalue(0); // Start at top
        sp.getContent().setOnScroll(scrollEvent -> {
            double deltaY = scrollEvent.getDeltaY() * 3; // Adjust '3' to your liking
            double width = sp.getContent().getBoundsInLocal().getHeight();
            double vvalue = sp.getVvalue();
            sp.setVvalue(vvalue + -deltaY / width);
        });


        addGallery.setOnMouseClicked(e -> uploadImageGallery());
        addGallery.setCursor(javafx.scene.Cursor.HAND);

        popupManager = new PopupManager(popupHost, overlay);

        logo.setOnMouseEntered(e -> logo.setCursor(javafx.scene.Cursor.HAND));
        logo.setOnMouseExited(e -> logo.setCursor(javafx.scene.Cursor.DEFAULT));
        logo.setOnMouseClicked(e -> openHomePage());

        searchButton.setOnAction(e -> {
            if (!searchField.getText().isEmpty()) {
                SearchQuery.getInstance().setSearchQuery(searchField.getText());
                openSearchResult();}});

        //banner.setPreserveRatio(true);


        mainShowcase.setPreserveRatio(true);

        // Bind ImageView size to container size (responsive)
        mainShowcase.fitWidthProperty().bind(mainShowcaseContainer.widthProperty());
        mainShowcase.fitHeightProperty().bind(mainShowcaseContainer.heightProperty());


        //double doubleParentWidth = parent.getWidth();
        //gallery.setPrefWrapLength(doubleParentWidth); // or bind it to parent width
        gallery.setAlignment(Pos.TOP_CENTER);



        // 5. Configure slideshow buttons
        btnNext.setOnAction(e -> nextSlide());
        btnPrev.setOnAction(e -> prevSlide());



        rect.setManaged(false); // IMPORTANT: rectangle no longer affects layout
        stack.widthProperty().addListener((obs, oldV, newV) ->
                rect.setWidth(newV.doubleValue()));

        stack.heightProperty().addListener((obs, oldV, newV) ->
                rect.setHeight(newV.doubleValue()));

        // 1. Make the image preserve its aspect ratio so it doesn't look stretched
        banner.setPreserveRatio(true);

        // Force the banner container to follow the image's scaled height
        // upload should be more than 300 in height
        stackProfile.prefHeightProperty().bind(banner.boundsInParentProperty().map(bounds -> 300));
        stackProfile.minHeightProperty().bind(stackProfile.prefHeightProperty());

        bannerClipPane.widthProperty().addListener((obs, oldVal, newVal) -> applyBannerCoverLogic());

    }


    public void setupPricingTab() {
        // 1. Clear existing (if refreshing)
        pricingLayout.getChildren().clear();

        // 2. Load existing cards from DB (Placeholder for now)
        loadCardsFromDB();

    }
    private void loadCardsFromDB() {
        int userId = RequestUser.getInstance().getUserId();
        List<PricingTier> tiers = PricingDAO.getPricingByUserId(userId);

        for (PricingTier tier : tiers) {
            Image cardImg = (tier.getImage() != null) ?
                    new Image(new ByteArrayInputStream(tier.getImage())) :
                    new Image(getClass().getResourceAsStream("/images/default_pricing.png"));

            // Pass the ID and a refresh callback
            addPricingCardUI(tier.getId(), tier.getPrice(), tier.getTitle(), tier.getDescription(), cardImg);
        }
    }

    private void addCreateNewCard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/pricing-card.fxml"));
            HBox card = loader.load();

            PricingCardController controller = loader.getController();
            controller.setCreateMode(() -> {
                System.out.println("Opening Popup...");
                popupManager.show("edit_pricing.fxml");
            });

            pricingLayout.getChildren().add(card);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void addPricingCardUI(int id, double price, String title, String desc, Image img) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/pricing-card.fxml"));
            HBox card = loader.load();

            PricingCardController controller = loader.getController();
            // Pass 'this::setupPricingTab' as the refresh method
            controller.setDataMode(id, price, title, desc, img, this::setupPricingTab);

            int index = Math.max(0, pricingLayout.getChildren().size() - 1);
            pricingLayout.getChildren().add(index, card);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void addImageFromDB(Image img) {
        if (img == null || img.isError()) return;

        ImageView iv = new ImageView(img);
        iv.setPreserveRatio(true);
        iv.setFitHeight(200); // Your unifiedHeight
        iv.setFitWidth(600);

        // 1. Setup Hover Animation
        iv.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), iv);
            st.setToX(1.08); st.setToY(1.08);
            st.play();
        });
        iv.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), iv);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });

        // 2. Setup Click to Showcase
        iv.setOnMouseClicked(e -> {
            mainShowcase.setImage(iv.getImage());
            currentSlide = slideshowImages.indexOf(iv);
        });

        // 3. Add to the Lists and UI
        slideshowImages.add(iv);
        gallery.getChildren().add(iv);

        // 4. Update Main Showcase if it's the first image
        if (slideshowImages.size() == 1) {
            mainShowcase.setImage(img);
        }
    }

    private void nextSlide() {
        if (slideshowImages.isEmpty()) return;
        currentSlide = (currentSlide + 1) % slideshowImages.size();
        mainShowcase.setImage(slideshowImages.get(currentSlide).getImage());
    }

    private void prevSlide() {
        if (slideshowImages.isEmpty()) return;
        currentSlide = (currentSlide - 1 + slideshowImages.size()) % slideshowImages.size();
        mainShowcase.setImage(slideshowImages.get(currentSlide).getImage());
    }

    public void closePopup(){
        popupManager.close();
    }

    private void onLoginVisitor() {
        viewLogout.setVisible(false);
        viewViewer.setVisible(true);
        viewOwner.setVisible(false);
        setupPricingTab();
        followButton.setVisible(true);
        editAbout.setVisible(false);
    }
    private void onLogout() {
        viewLogout.setVisible(true);
        viewViewer.setVisible(false);
        viewOwner.setVisible(false);
        setupPricingTab();
        followButton.setVisible(false);
        editAbout.setVisible(false);
    }
    private void onLoginOwner() {
        viewLogout.setVisible(false);
        viewViewer.setVisible(false);
        viewOwner.setVisible(true);
        followButton.setVisible(false);
        editAbout.setVisible(true);

        // 3. ALWAYS add the "Create New" card at the end
        setupPricingTab();
        addCreateNewCard();
        profilepic.setOnMouseClicked(e -> popupManager.show("edit_profile.fxml"));
        editAbout.setOnAction(e -> popupManager.show("edit_about.fxml"));
    }
    private void setupUser() {

        int userId = RequestUser.getInstance().getUserId();

        String sql = """
    SELECT u.username, p.profile_pic, p.banner_pic, p.headline 
    FROM users u 
    JOIN user_profile p ON u.id = p.user_id 
    WHERE u.id = ?
""";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                usernameLabel.setText(rs.getString("username"));
                headline.setText(rs.getString("headline"));

                InputStream profileStream = rs.getBinaryStream("profile_pic");
                if (profileStream != null) {
                    profilepic.setImage(new Image(profileStream));
                }
                else{
                    profilepic.setImage(
                            new Image("/images/default_profile.png")
                    );
                }

                InputStream bannerStream = rs.getBinaryStream("banner_pic");
                if (bannerStream != null) {
                    banner.setImage(new Image(bannerStream));
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        // Inside your initialize or loadProfile method
        int targetUserId = RequestUser.getInstance().getUserId();
        //followerLabel.setText(count + " Followers");
        int myId = Session.getInstance().getId();

// Toggle Button Logic
        aboutUserLabel.setText("About " + RequestUser.getInstance().getUsername());
        locationLabel.setText(AboutDAO.getLocation(RequestUser.getInstance().getUserId()));
        userDescription.setText(AboutDAO.getDescription(RequestUser.getInstance().getUserId()));
        if (FollowingDAO.isFollowing(myId, targetUserId)) {
            followButton.setText("Unfollow");
        } else {
            followButton.setText("Follow");
        }
        followButton.setOnAction(e -> {

            if (FollowingDAO.isFollowing(myId, targetUserId)) {
                FollowingDAO.unfollow(myId, targetUserId);
                followButton.setText("Follow");
            } else {
                FollowingDAO.follow(myId, targetUserId);
                followButton.setText("Unfollow");
            }
            // Refresh count label
            //followerLabel.setText(FollowerDAO.getFollowerCount(targetUserId) + " Followers");
        });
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

    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/finalprojectoop/home_page.fxml"));
            Parent root = loader.load();

            Scene scene = logo.getScene(); // get the existing scene
            scene.setRoot(root);                 // swap the root
            scene.getStylesheets().add(getClass().getResource("/com/example/finalprojectoop/style.css").toExternalForm());
             // add your CSS

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // Add this new method to your Controller
    private void applyBannerCoverLogic() {
        double containerWidth = bannerClipPane.getWidth();
        double containerHeight = 350.0; // Your fixed banner height

        // Re-apply the clip every time logic runs to ensure it's synced
        Rectangle clip = new Rectangle(containerWidth, containerHeight);
        bannerClipPane.setClip(clip);

        Image img = banner.getImage();
        if (img != null && containerWidth > 0) {
            double imgWidth = img.getWidth();
            double imgHeight = img.getHeight();

            double scale = Math.max(containerWidth / imgWidth, containerHeight / imgHeight);

            banner.setFitWidth(imgWidth * scale);
            banner.setFitHeight(imgHeight * scale);

            // This centers the image. If it's still overlapping the logo,
            // it's because the clip (above) isn't working or setLayoutY is wrong.
            banner.setLayoutX((containerWidth - banner.getFitWidth()) / 2);
            banner.setLayoutY((containerHeight - banner.getFitHeight()) / 2);
        }
    }


    @FXML
    private void uploadImageGallery() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.gif")
        );

        File file = fileChooser.showOpenDialog(addGallery.getScene().getWindow());

        if (file != null) {
            try {
                // 1. Convert File to byte array
                byte[] imageBytes = Files.readAllBytes(file.toPath());

                // 2. Save to Database
                int userId = RequestUser.getInstance().getUserId();
                GalleryDAO dao = new GalleryDAO();

                if (dao.uploadImage(userId, imageBytes)) {
                    // 3. Update UI immediately
                    Image img = new Image(new ByteArrayInputStream(imageBytes));
                    addImageFromDB(img);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private void loadGallery(int userId) {
        GalleryDAO dao = new GalleryDAO();
        List<byte[]> imageList = dao.getImagesByUserId(userId);

        for (byte[] bytes : imageList) {
            Image img = new Image(new ByteArrayInputStream(bytes));
            addImageFromDB(img);
        }
    }

    private void imageGlow() {
        // 1. Configure the glow layer
        glowImage = new ImageView();
        glowImage.setPreserveRatio(true);
        glowImage.setManaged(false); // Prevents layout glitches
        glowImage.setOpacity(0.15);
        glowImage.setScaleX(1.5);    // Make it slightly larger for the "glow" look
        glowImage.setScaleY(1.5);
        glowImage.setEffect(new javafx.scene.effect.GaussianBlur(60));
        // Position it behind the main showcase
        mainShowcaseContainer.getChildren().add(0, glowImage);
        glowImage.layoutXProperty().bind(mainShowcase.layoutXProperty());
        glowImage.layoutYProperty().bind(mainShowcase.layoutYProperty());

        // 2. Responsive binding
        mainShowcase.fitWidthProperty().bind(mainShowcaseContainer.widthProperty());
        mainShowcase.fitHeightProperty().bind(mainShowcaseContainer.heightProperty());
        glowImage.fitWidthProperty().bind(mainShowcaseContainer.widthProperty());
        glowImage.fitHeightProperty().bind(mainShowcaseContainer.heightProperty());

        // 3. The "Sync" Listener
        mainShowcase.imageProperty().addListener((obs, old, newImg) -> {
            if (newImg != null) {
                glowImage.setImage(newImg);
            }
        });

        // 4. Initial Sync: If images are already loaded from DB, show the first one
        if (!slideshowImages.isEmpty()) {
            Image first = slideshowImages.get(0).getImage();
            mainShowcase.setImage(first);
            glowImage.setImage(first);
        }
    }


}
