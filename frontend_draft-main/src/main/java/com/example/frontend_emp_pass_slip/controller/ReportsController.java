package com.example.frontend_emp_pass_slip.controller;

import com.example.frontend_emp_pass_slip.model.ReportSummary;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class ReportsController {

    @FXML private Label totalSlipsLabel;
    @FXML private Label currentlyOutLabel;
    @FXML private Label officialLabel;
    @FXML private Label avgDurationLabel;
    @FXML private TableView<ReportSummary> reportsTable;
    @FXML private TableColumn<ReportSummary, String> departmentCol;
    @FXML private TableColumn<ReportSummary, Integer> totalCol;
    @FXML private TableColumn<ReportSummary, Integer> officialCol;
    @FXML private TableColumn<ReportSummary, Integer> personalCol;
    @FXML private TableColumn<ReportSummary, String> avgDurationCol;

    @FXML
    public void initialize() {
        departmentCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalSlips"));
        officialCol.setCellValueFactory(new PropertyValueFactory<>("official"));
        personalCol.setCellValueFactory(new PropertyValueFactory<>("personal"));
        avgDurationCol.setCellValueFactory(new PropertyValueFactory<>("avgDuration"));

        reportsTable.setItems(FXCollections.observableArrayList(
                new ReportSummary("Administration", 2, 2, 0, "1h 10m"),
                new ReportSummary("Engineering", 3, 2, 1, "2h 05m"),
                new ReportSummary("Finance", 1, 0, 1, "0h 45m")
        ));

        totalSlipsLabel.setText("6");
        currentlyOutLabel.setText("1");
        officialLabel.setText("4");
        avgDurationLabel.setText("1h 35m");
    }
}
