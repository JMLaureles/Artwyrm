package com.example.finalprojectoop;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ExitWindow {
    public void exitWindow(StackPane exitStack) {
        exitStack.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                        showExitDialog(exitStack);
                    }
                });
            }
        });
    }
    private void showExitDialog(StackPane exitStack) {
        Stage dialog = new Stage();
        dialog.initOwner(exitStack.getScene().getWindow());
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialog.setTitle("Confirm Exit");

        VBox vbox = new VBox(10);
        vbox.setStyle("-fx-background-color: #222; -fx-padding: 20;");
        vbox.setAlignment(javafx.geometry.Pos.CENTER);

        javafx.scene.text.Text text = new javafx.scene.text.Text("Are you sure you want to exit?");
        text.setFill(javafx.scene.paint.Color.WHITE);

        HBox buttons = new HBox(10);
        buttons.setAlignment(javafx.geometry.Pos.CENTER);
        javafx.scene.control.Button yes = new javafx.scene.control.Button("Yes");
        javafx.scene.control.Button no = new javafx.scene.control.Button("No");

        yes.setOnAction(e -> {
            ((Stage) exitStack.getScene().getWindow()).close(); // close main window
            dialog.close();
        });
        no.setOnAction(e -> dialog.close());

        buttons.getChildren().addAll(yes, no);
        vbox.getChildren().addAll(text, buttons);

        dialog.setScene(new javafx.scene.Scene(vbox));
        dialog.show();
    }
}
