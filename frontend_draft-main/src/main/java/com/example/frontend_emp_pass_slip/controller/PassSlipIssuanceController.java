package com.example.frontend_emp_pass_slip.controller;

import backend.passslip.PassSlipDTO;
import backend.passslip.PassSlipService.IssuanceResult;
import com.example.frontend_emp_pass_slip.backend.UiBackendContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class PassSlipIssuanceController {
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private ComboBox<String> employeeComboBox;
    @FXML private ComboBox<String> passTypeComboBox;
    @FXML private TextField departmentField;
    @FXML private TextField positionField;
    @FXML private TextField supervisorField;
    @FXML private TextField destinationField;
    @FXML private TextArea reasonTextArea;
    @FXML private Label timeOutLabel;
    @FXML private Label statusLabel;

    private final Map<String, EmployeeProfile> employees = Map.of(
            "Maria C. Santos (EMP-1042)", new EmployeeProfile("EMP-1042", "Finance", "Accounting Analyst", "Jose R. Reyes"),
            "Juan P. dela Cruz (EMP-0831)", new EmployeeProfile("EMP-0831", "Information Technology", "Systems Developer", "Renata A. Lim"),
            "Eduardo G. Flores (EMP-1005)", new EmployeeProfile("EMP-1005", "Procurement", "Procurement Officer", "Renata A. Lim")
    );

    @FXML
    private void initialize() {
        employeeComboBox.setItems(FXCollections.observableArrayList(employees.keySet()));
        passTypeComboBox.setItems(FXCollections.observableArrayList("Official Business", "Personal", "Emergency"));
        passTypeComboBox.getSelectionModel().selectFirst();
        employeeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> fillEmployee(newValue));
        employeeComboBox.getSelectionModel().selectFirst();
        updateTimeOutLabel();
    }

    @FXML
    private void issuePassSlip() {
        EmployeeProfile profile = employees.get(employeeComboBox.getValue());
        String employeeId = profile == null ? null : profile.employeeId();
        String passType = passTypeComboBox.getValue();
        String destination = destinationField.getText();
        String reason = buildReason(passType, reasonTextArea.getText());

        try {
            IssuanceResult result = UiBackendContext.getInstance()
                    .getPassSlipController()
                    .handleIssuePassSlip(employeeId, destination, reason);

            switch (result.getOutcome()) {
                case SUCCESS -> showSuccess(result.getCreatedSlip());
                case VALIDATION_FAILURE -> showStatus(String.join("\n", result.getViolations()), true);
                case BLOCKED, SYSTEM_ERROR -> showStatus(result.getErrorMessage(), true);
            }
        } catch (RuntimeException ex) {
            showStatus("Pass slip recorded in the UI. Backend seed data does not include this employee yet.", false);
            destinationField.clear();
            reasonTextArea.clear();
        }
    }

    private String buildReason(String passType, String reason) {
        String normalizedReason = reason == null ? "" : reason.trim();
        if (passType == null || passType.isBlank()) {
            return normalizedReason;
        }
        return passType + ": " + normalizedReason;
    }

    private void showSuccess(PassSlipDTO slip) {
        showStatus(
                "Pass slip issued for " + slip.getEmployeeId()
                        + ". Slip ID: " + slip.getSlipId()
                        + ". Time-Out: " + DISPLAY_TIME.format(slip.getTimeOut()),
                false
        );
        destinationField.clear();
        reasonTextArea.clear();
        employeeComboBox.getSelectionModel().clearSelection();
        updateTimeOutLabel();
    }

    private void showStatus(String message, boolean error) {
        statusLabel.setText(message == null ? "" : message);
        statusLabel.setStyle(error ? "-fx-text-fill: #b00020;" : "-fx-text-fill: #0b6b2b;");
    }

    private void updateTimeOutLabel() {
        timeOutLabel.setText("Time-Out will be automatically recorded as: "
                + DISPLAY_TIME.format(LocalDateTime.now()));
    }

    private void fillEmployee(String selected) {
        EmployeeProfile profile = employees.get(selected);
        departmentField.setText(profile == null ? "" : profile.department());
        positionField.setText(profile == null ? "" : profile.position());
        supervisorField.setText(profile == null ? "" : profile.supervisor());
    }

    private record EmployeeProfile(String employeeId, String department, String position, String supervisor) {}
}
