package com.example.finalprojectoop;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;

import java.io.IOException;

public class RequestPage {
    public void requestHomePage(ImageView homeButton) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Parent root = loader.load();

            Scene scene = homeButton.getScene(); // get the existing scene
            scene.setRoot(root);                 // swap the root
            scene.getStylesheets().add(
                    getClass().getResource("style.css").toExternalForm()
            ); // add your CSS

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
