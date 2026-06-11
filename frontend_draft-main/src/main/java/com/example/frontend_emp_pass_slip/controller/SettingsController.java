package com.example.frontend_emp_pass_slip.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SettingsController {
    @FXML private Label lastLoginLabel;
    @FXML private TextField timeFormatField;
    @FXML private TextField dateFormatField;
    @FXML private TextField autoLogoutField;
    @FXML private Label statusLabel;

    @FXML
    private void initialize() {
        lastLoginLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    @FXML
    private void saveSettings() {
        if (timeFormatField.getText().isBlank()
                || dateFormatField.getText().isBlank()
                || autoLogoutField.getText().isBlank()) {
            statusLabel.setText("Please complete all settings fields.");
            statusLabel.setStyle("-fx-text-fill: #b00020;");
            return;
        }

        statusLabel.setText("Settings saved for this session.");
        statusLabel.setStyle("-fx-text-fill: #0b6b2b;");
    }

    @FXML
    private void showUnavailable() {
        statusLabel.setText("This action is not connected yet.");
        statusLabel.setStyle("-fx-text-fill: #555555;");
    }
}
