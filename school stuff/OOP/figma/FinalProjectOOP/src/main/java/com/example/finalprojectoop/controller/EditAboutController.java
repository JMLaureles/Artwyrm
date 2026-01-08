package com.example.finalprojectoop.controller;

import com.example.finalprojectoop.PopupManager;
import com.example.finalprojectoop.Session;
import com.example.finalprojectoop.Database;
import com.example.finalprojectoop.dao.AboutDAO;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class EditAboutController {
    @FXML private TextField locationField;
    @FXML private TextArea descriptionArea;

    private PopupManager popupManager;

    public void setPopupManager(PopupManager popupManager) {
        this.popupManager = popupManager;
    }

    @FXML
    private void handleSave() {
        int userId = Session.getInstance().getId();
        String location = locationField.getText();
        String description = descriptionArea.getText();

        // Use your existing DAO
        AboutDAO.insertAbout(userId, location, description);

        // Close and ideally you would call a refresh method here
        popupManager.close();
    }

    @FXML
    private void handleCancel() {
        popupManager.close();
    }
}