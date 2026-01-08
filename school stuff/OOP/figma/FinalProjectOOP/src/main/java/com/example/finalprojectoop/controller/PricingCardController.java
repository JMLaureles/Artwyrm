package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.RequestUser;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.dao.PricingDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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
    @FXML
    Button orderButton, deleteButton;


    // Call this for existing data
    public void setDataMode(int pricingId, double price, String title, String desc, Image img, Runnable onDeleteUI) {
        onCreate.setVisible(true);
        createNew.setVisible(false);

        labelPrice.setText(price + "$");
        labelTitle.setText(title);
        labelDescription.setText(desc);
        imagePreview.setImage(img);

        if (Session.getInstance().getId() == RequestUser.getInstance().getUserId()){
            orderButton.setVisible(false);
            deleteButton.setVisible(true);

            // Set the delete action
            deleteButton.setOnAction(e -> {
                // 1. Delete from Database
                PricingDAO.deletePricing(pricingId);
                // 2. Trigger the UI refresh in UserPageController
                onDeleteUI.run();
            });
        } else {
            orderButton.setVisible(true);
            deleteButton.setVisible(false);
        }
    }
    // Call this for the "Plus" button
    public void setCreateMode(Runnable onAction) {
        onCreate.setVisible(false);
        createNew.setVisible(true);

        createNew.setOnMouseClicked(e -> onAction.run());
        createNew.setCursor(javafx.scene.Cursor.HAND);
    }
}
