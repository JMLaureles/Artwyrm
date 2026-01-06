package com.example.finalprojectoop;

import javafx.scene.control.DatePicker;
import javafx.scene.control.TextInputControl;
import javafx.scene.text.Text;

public class ValidationUtil {

    private static final String ERROR_STYLE =
            "-fx-border-color: red; -fx-border-width: 1;";

    private static final String CLEAR_STYLE =
            "-fx-border-color: black; -fx-border-width: 0.1;";

    /* ===== Text Fields / Password Fields ===== */

    public static boolean isBlank(TextInputControl field) {
        if (field.getText().isEmpty()) {
            setError(field);
            return true;
        }
        clearError(field);
        return false;
    }

    public static void setError(TextInputControl field) {
        field.setStyle(ERROR_STYLE);
    }

    public static void clearError(TextInputControl field) {
        field.setStyle(CLEAR_STYLE);
    }

    /* ===== DatePicker ===== */

    public static boolean isNull(DatePicker picker) {
        if (picker.getValue() == null) {
            picker.getEditor().setStyle(ERROR_STYLE);
            return true;
        }
        picker.getEditor().setStyle("");
        return false;
    }

    /* ===== Error Text ===== */

    public static void showError(Text text, String message) {
        text.setText(message);
        text.setVisible(true);
    }

    public static void hideError(Text text) {
        text.setVisible(false);
    }

    /* ===== Pop-up Alert Window ===== */

    public static void showPopUpError(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null); // Removes the default header icon area
        alert.setContentText(message);

        // Styling the Alert to match your #111318 theme
        javafx.scene.control.DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #111318; -fx-border-color: #0C99F4; -fx-border-width: 2;");

        // Target the internal labels to turn text white
        dialogPane.lookupAll(".label").forEach(node ->
                node.setStyle("-fx-text-fill: white; -fx-font-family: 'System';")
        );

        alert.showAndWait();
    }
}
