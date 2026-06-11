package com.example.frontend_emp_pass_slip.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class MainLayoutController {

    @FXML private StackPane contentArea;
    @FXML private ToggleButton dashboardButton;

    @FXML
    private void initialize() {
        dashboardButton.setSelected(true);
        loadDashboard();
    }

    @FXML private void loadDashboard() { loadView("Dashboard.fxml"); }
    @FXML private void loadEmployeeMgmt() { loadView("EmployeeManagement.fxml"); }
    @FXML private void loadPassSlip() { loadView("PassSlipIssuance.fxml"); }
    @FXML private void loadMonitoring() { loadView("Monitoring.fxml"); }
    @FXML private void loadReports() { loadView("Reports.fxml"); }
    @FXML private void loadSettings() { loadView("Settings.fxml"); }

    private void loadView(String fxmlFileName) {
        try {
            // Adjust the path below to match your folder structure exactly
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/frontend_emp_pass_slip/view/" + fxmlFileName));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading: " + fxmlFileName);
        }
    }

    @FXML
    private void logout() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/frontend_emp_pass_slip/view/Login.fxml"));
        Scene scene = new Scene(loader.load(), 1280, 768);
        Stage stage = (Stage) contentArea.getScene().getWindow();
        stage.setScene(scene);
        stage.centerOnScreen();
    }
}
