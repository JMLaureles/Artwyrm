package com.example.finalprojectoop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

public class PricingCardController {
    @FXML private HBox onCreate, createNew;
    @FXML private Label labelPrice, labelTitle;
    @FXML private Text labelDescription;
    @FXML private ImageView imagePreview;

    // Call this for existing data
    public void setDataMode(double price, String title, String desc, Image img) {
        onCreate.setVisible(true);
        createNew.setVisible(false);

        labelPrice.setText(String.valueOf(price) + "$");
        labelTitle.setText(title);
        labelDescription.setText(desc);
        imagePreview.setImage(img);
    }

    // Call this for the "Plus" button
    public void setCreateMode(Runnable onAction) {
        onCreate.setVisible(false);
        createNew.setVisible(true);

        createNew.setOnMouseClicked(e -> onAction.run());
        createNew.setCursor(javafx.scene.Cursor.HAND);
    }
}
