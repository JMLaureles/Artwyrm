package com.example.finalprojectoop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

public class PricingCardController {

    @FXML private Label labelPrice;
    @FXML private Label labelTitle;
    @FXML private Text labelDescription;
    @FXML private ImageView imagePreview;

    public void setData(String price, String title, String description, String imageUrl) {
        labelPrice.setText(price);
        labelTitle.setText(title);
        labelDescription.setText(description);

        if (imageUrl != null) {
            imagePreview.setImage(new Image(imageUrl));
        }
    }
}
