package com.example.finalprojectoop;

import com.example.finalprojectoop.controller.EditProfileController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

public class PopupManager {

    private final StackPane popupHost;
    private final Rectangle overlay;

    public PopupManager(StackPane popupHost, Rectangle overlay) {
        this.popupHost = popupHost;
        this.overlay = overlay;
    }
    /*
    public void show(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );
            Parent popup = loader.load();

            popupHost.getChildren().setAll(popup);

            overlay.setVisible(true);
            overlay.setManaged(true);

            popupHost.setVisible(true);
            popupHost.setManaged(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/
    public void show(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent popup = loader.load(); // This is where it was crashing

            Object controller = loader.getController();
            if (controller instanceof EditProfileController editController) {
                editController.setPopupManager(this);
            }

            popupHost.getChildren().setAll(popup);

            // Re-enable these!
            overlay.setVisible(true);
            overlay.setManaged(true);
            popupHost.setVisible(true);
            popupHost.setManaged(true);

        } catch (Exception e) {
            System.err.println("Popup Load Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void close() {
        popupHost.getChildren().clear();
        popupHost.setVisible(false);
        popupHost.setManaged(false);

        overlay.setVisible(false);
        overlay.setManaged(false);
    }
}
