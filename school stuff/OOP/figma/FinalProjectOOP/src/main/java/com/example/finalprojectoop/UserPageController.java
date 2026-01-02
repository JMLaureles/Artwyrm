package com.example.finalprojectoop;

import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

public class UserPageController {
    @FXML
    private StackPane exitStack;
    ExitWindow exitWindow = new ExitWindow();
    @FXML
    ImageView banner;
    @FXML
    VBox parent;
    @FXML
    ImageView profilepic;
    @FXML
    StackPane stackProfile;
    @FXML
    HBox hboxProfile;
    @FXML
    Label usernameLabel;
    @FXML
    VBox vboxInsideHBox;

    @FXML
    private ImageView mainShowcase;
    @FXML
    private StackPane mainShowcaseContainer; // or VBox/HBox
    @FXML
    private FlowPane gallery;
    //for database
    //Image img = new Image("file:path_to_image.png"); // or from InputStream
    //mainShowcase.setImage(img);
    @FXML private Button btnPrev;
    @FXML private Button btnNext;
    @FXML private Rectangle rect;
    @FXML private StackPane stack;

    private ImageView glowImage;

    private final List<ImageView> slideshowImages = new ArrayList<>();
    private int currentSlide = 0;

    @FXML
    private VBox pricingLayout; // Add this in your Pricing tab to contain cards

    public void initialize() {




        // Make banner scale with parent width and preserve ratio
        //banner.setPreserveRatio(true);
        //banner.fitWidthProperty().bind(hboxProfile.widthProperty());
        // Background banner scales with parent width, preserves aspect ratio
        banner.fitWidthProperty().bind(parent.widthProperty());
        banner.setPreserveRatio(true);
        stackProfile.prefWidthProperty().bind(parent.widthProperty());

        mainShowcase.setPreserveRatio(true);

        // Bind ImageView size to container size (responsive)
        mainShowcase.fitWidthProperty().bind(mainShowcaseContainer.widthProperty());
        mainShowcase.fitHeightProperty().bind(mainShowcaseContainer.heightProperty());

        glowImage = new ImageView();
        glowImage.setPreserveRatio(true);

        glowImage.fitWidthProperty().bind(mainShowcaseContainer.widthProperty());
        glowImage.fitHeightProperty().bind(mainShowcaseContainer.heightProperty());

        glowImage.setManaged(false);//fixes StackPane fixed sizing bug

        // Make it larger
        glowImage.setScaleX(2);
        glowImage.setScaleY(2);


        // Position it behind mainShowcase

        //Rectangle clip = new Rectangle();
        //clip.widthProperty().bind(mainShowcaseContainer.widthProperty());
        //clip.heightProperty().bind(mainShowcaseContainer.heightProperty());
        //mainShowcaseContainer.setClip(clip);


        //glowImage.setClip(mainShowcaseContainer); //doesn't work


        // Start invisible
        glowImage.setOpacity(0.1);

        mainShowcaseContainer.getChildren().add(0, glowImage);
        glowImage.layoutXProperty().bind(mainShowcase.layoutXProperty());
        glowImage.layoutYProperty().bind(mainShowcase.layoutYProperty());


        // When the main image changes, sync the glow layer
        mainShowcase.imageProperty().addListener((obs, old, newImg) -> {
            glowImage.setImage(newImg);
        });

        double unifiedHeight = 200; // target height for ALL images

        for (Node node : gallery.getChildren()) {
            if (node instanceof ImageView iv) {

                iv.setPreserveRatio(true);
                iv.setFitHeight(unifiedHeight);
                iv.setFitWidth(unifiedHeight * 3);

                // Smooth hover effect
                iv.setOnMouseEntered(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(150), iv);
                    st.setToX(1.08);
                    st.setToY(1.08);
                    st.play();
                });

                iv.setOnMouseExited(e -> {
                    ScaleTransition st = new ScaleTransition(Duration.millis(150), iv);
                    st.setToX(1.0);
                    st.setToY(1.0);
                    st.play();
                });


                // Click → update main showcase
                iv.setOnMouseClicked(e -> {
                    mainShowcase.setImage(iv.getImage());
                    currentSlide = slideshowImages.indexOf(iv);
                });

                // Add only if image is valid
                if (iv.getImage() != null && !iv.getImage().isError()) {
                    slideshowImages.add(iv);
                }
            }
        }

        //double doubleParentWidth = parent.getWidth();
        //gallery.setPrefWrapLength(doubleParentWidth); // or bind it to parent width
        gallery.setAlignment(Pos.TOP_CENTER);

        // 4. Show first image
        if (!slideshowImages.isEmpty()) {
            mainShowcase.setImage(slideshowImages.get(0).getImage());
        }

        // 5. Configure slideshow buttons
        btnNext.setOnAction(e -> nextSlide());
        btnPrev.setOnAction(e -> prevSlide());

        DropShadow glow = new DropShadow();
        glow.setRadius(30);           // how far the blur spreads
        glow.setSpread(0.1);          // how “thick” the glow looks
        glow.setColor(Color.web("#0C99F4", 0.1)); // glow color + opacity

        mainShowcase.setEffect(glow);


        rect.setManaged(false); // IMPORTANT: rectangle no longer affects layout
        stack.widthProperty().addListener((obs, oldV, newV) ->
                rect.setWidth(newV.doubleValue()));

        stack.heightProperty().addListener((obs, oldV, newV) ->
                rect.setHeight(newV.doubleValue()));


        //loadPricingFromDatabase();
        exitWindow.exitWindow(exitStack);


    }
    /*public void loadPricingFromDatabase() {
        List<PricingItem> items = database.getPricingItems();

        for (PricingItem item : items) {

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/pricing-card.fxml"));
                HBox card = loader.load();

                PricingCardController controller = loader.getController();
                controller.setData(
                        item.getPrice(),
                        item.getTitle(),
                        item.getDescription(),
                        item.getImageUrl()
                );

                pricingLayout.getChildren().add(card);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }*/


    public void addImageFromDB(Image img) {
        ImageView iv = new ImageView(img);
        iv.setPreserveRatio(true);
        iv.setFitHeight(200);
        iv.setFitWidth(600);

        gallery.getChildren().add(iv);
        slideshowImages.add(iv);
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



}
