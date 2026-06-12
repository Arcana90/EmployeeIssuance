package com.example.frontend_emp_pass_slip.controller;

import backend.passslip.ReportDepartmentSummary;
import backend.passslip.ReportsJdbcRepository;
import backend.passslip.ReportsStats;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class ReportsController {

    @FXML private Label totalSlipsLabel;
    @FXML private Label currentlyOutLabel;
    @FXML private Label officialLabel;
    @FXML private Label avgDurationLabel;

    @FXML private TableView<ReportDepartmentSummary> reportsTable;
    @FXML private TableColumn<ReportDepartmentSummary, String> departmentCol;
    @FXML private TableColumn<ReportDepartmentSummary, Integer> totalCol;
    @FXML private TableColumn<ReportDepartmentSummary, Integer> officialCol;
    @FXML private TableColumn<ReportDepartmentSummary, Integer> personalCol;
    @FXML private TableColumn<ReportDepartmentSummary, String> avgDurationCol;

    private final ReportsJdbcRepository reportsRepository = new ReportsJdbcRepository();

    @FXML
    public void initialize() {
        setupTableColumns();
        loadReportsFromDatabase();
    }

    private void setupTableColumns() {
        departmentCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDepartment()));

        totalCol.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getTotalSlips()));

        officialCol.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getOfficial()));

        personalCol.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getPersonal()));

        avgDurationCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getAvgDuration()));
    }

    private void loadReportsFromDatabase() {
        ReportsStats stats = reportsRepository.getStats();

        totalSlipsLabel.setText(String.valueOf(stats.getTotalSlips()));
        currentlyOutLabel.setText(String.valueOf(stats.getCurrentlyOut()));
        officialLabel.setText(String.valueOf(stats.getOfficial()));
        avgDurationLabel.setText(stats.getAvgDuration());

        reportsTable.setItems(FXCollections.observableArrayList(
                reportsRepository.findDepartmentSummaries()
        ));
    }
}