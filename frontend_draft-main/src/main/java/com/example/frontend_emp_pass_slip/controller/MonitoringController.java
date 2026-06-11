package com.example.frontend_emp_pass_slip.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class MonitoringController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label countLabel;
    @FXML private TableView<MonitoringRecord> monitoringTable;
    @FXML private TableColumn<MonitoringRecord, String> slipNoColumn;
    @FXML private TableColumn<MonitoringRecord, String> employeeIdColumn;
    @FXML private TableColumn<MonitoringRecord, String> departmentColumn;
    @FXML private TableColumn<MonitoringRecord, String> dateColumn;
    @FXML private TableColumn<MonitoringRecord, String> nameColumn;
    @FXML private TableColumn<MonitoringRecord, String> timeOutColumn;
    @FXML private TableColumn<MonitoringRecord, String> timeInColumn;
    @FXML private TableColumn<MonitoringRecord, String> durationColumn;
    @FXML private TableColumn<MonitoringRecord, String> typeColumn;
    @FXML private TableColumn<MonitoringRecord, String> statusColumn;

    private final ObservableList<MonitoringRecord> records = FXCollections.observableArrayList(
            new MonitoringRecord("PS-2026-0091", "EMP-0831", "Juan P. dela Cruz", "IT", "2026-06-11", "10:00", "-", "Active", "Personal", "OUT"),
            new MonitoringRecord("PS-2026-0092", "EMP-1005", "Eduardo G. Flores", "Procurement", "2026-06-11", "09:30", "-", "Active", "Official", "OUT"),
            new MonitoringRecord("PS-2026-0087", "EMP-1042", "Maria C. Santos", "Finance", "2026-06-11", "08:00", "09:45", "1h 45m", "Official", "Returned"),
            new MonitoringRecord("PS-2026-0088", "EMP-0617", "Ana B. Reyes", "HR", "2026-06-11", "07:30", "09:00", "1h 30m", "Personal", "Returned"),
            new MonitoringRecord("PS-2026-0085", "EMP-0772", "Patricia A. Gomez", "Legal", "2026-06-11", "07:00", "10:30", "3h 30m", "Official", "Returned"),
            new MonitoringRecord("PS-2026-0080", "EMP-0924", "Carlo M. Mendoza", "Operations", "2026-05-22", "13:00", "17:00", "4h", "Official", "Returned")
    );

    @FXML
    private void initialize() {
        slipNoColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().slipNo()));
        employeeIdColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().employeeId()));
        departmentColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().department()));
        dateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().date()));
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        timeOutColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().timeOut()));
        timeInColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().timeIn()));
        durationColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().duration()));
        typeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().type()));
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().status()));

        statusFilter.setItems(FXCollections.observableArrayList("All Status", "OUT", "Returned"));
        statusFilter.getSelectionModel().selectFirst();

        FilteredList<MonitoringRecord> filtered = new FilteredList<>(records, record -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters(filtered));
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters(filtered));
        monitoringTable.setItems(filtered);
        filtered.addListener((javafx.collections.ListChangeListener<MonitoringRecord>) change -> updateCount(filtered.size()));
        updateCount(filtered.size());

        monitoringTable.setOnMouseClicked(event -> {
            MonitoringRecord selected = monitoringTable.getSelectionModel().getSelectedItem();
            if (event.getClickCount() == 2 && selected != null && "OUT".equals(selected.status())) {
                showTimeInDialog(selected);
            }
        });
    }

    @FXML
    private void exportCsv() {
        // Placeholder until file export is added.
    }

    private void applyFilters(FilteredList<MonitoringRecord> filtered) {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue() == null ? "All Status" : statusFilter.getValue();
        filtered.setPredicate(record -> {
            boolean matchesQuery = query.isEmpty()
                    || record.name().toLowerCase().contains(query)
                    || record.slipNo().toLowerCase().contains(query)
                    || record.employeeId().toLowerCase().contains(query);
            boolean matchesStatus = "All Status".equals(status) || record.status().equals(status);
            return matchesQuery && matchesStatus;
        });
    }

    private void updateCount(int count) {
        countLabel.setText("Showing " + count + " of " + records.size() + " records");
    }

    private void showTimeInDialog(MonitoringRecord record) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Record Employee Time-In");
        dialog.setHeaderText("Record Employee Time-In: " + record.name());

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(12);
        form.setPadding(new Insets(8, 10, 4, 10));
        TextField timeInField = new TextField("23:48");
        ComboBox<String> remarks = new ComboBox<>(FXCollections.observableArrayList("Returned on time", "Returned late", "For review"));
        remarks.getSelectionModel().selectFirst();

        form.addRow(0, new Label("Slip No:"), new Label(record.slipNo()));
        form.addRow(1, new Label("Employee Name:"), new Label(record.name()));
        form.addRow(2, new Label("Department:"), new Label(record.department()));
        form.addRow(3, new Label("Time Out:"), new Label(record.timeOut()));
        form.addRow(4, new Label("Time In:"), timeInField);
        form.addRow(5, new Label("Remarks:"), remarks);

        dialog.getDialogPane().setContent(form);
        Button confirm = new Button("Confirm Time-In");
        confirm.getStyleClass().add("primary-button");
        confirm.setOnAction(event -> dialog.close());
        dialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CANCEL);
        dialog.getDialogPane().setExpandableContent(confirm);
        dialog.showAndWait();
    }

    private record MonitoringRecord(
            String slipNo,
            String employeeId,
            String name,
            String department,
            String date,
            String timeOut,
            String timeIn,
            String duration,
            String type,
            String status
    ) {}
}
