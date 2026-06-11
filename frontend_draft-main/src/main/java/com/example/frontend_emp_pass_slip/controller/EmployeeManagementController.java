package com.example.frontend_emp_pass_slip.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class EmployeeManagementController {
    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private TableView<EmployeeRecord> employeeTable;
    @FXML private TableColumn<EmployeeRecord, String> employeeIdColumn;
    @FXML private TableColumn<EmployeeRecord, String> nameColumn;
    @FXML private TableColumn<EmployeeRecord, String> departmentColumn;
    @FXML private TableColumn<EmployeeRecord, String> positionColumn;
    @FXML private TableColumn<EmployeeRecord, String> supervisorColumn;
    @FXML private TableColumn<EmployeeRecord, String> emailColumn;
    @FXML private TableColumn<EmployeeRecord, String> statusColumn;

    private final ObservableList<EmployeeRecord> employees = FXCollections.observableArrayList(
            new EmployeeRecord("EMP-1042", "Maria C. Santos", "Finance", "Accounting Analyst", "Jose R. Reyes", "m.santos@company.ph", "Remove"),
            new EmployeeRecord("EMP-0831", "Juan P. dela Cruz", "Information Technology", "Systems Developer", "Renata A. Lim", "jp.delacruz@company.ph", "Remove"),
            new EmployeeRecord("EMP-0617", "Ana B. Reyes", "Human Resources", "HR Officer", "Carmen V. Tan", "a.reyes@company.ph", "Remove"),
            new EmployeeRecord("EMP-0924", "Carlo M. Mendoza", "Operations", "Operations Supervisor", "Alvin B. Cruz", "cm.mendoza@company.ph", "Remove"),
            new EmployeeRecord("EMP-0556", "Liza R. Torres", "Finance", "Finance Officer", "Jose R. Reyes", "l.torres@company.ph", "Remove"),
            new EmployeeRecord("EMP-1188", "Roberto C. Cruz", "Administration", "Admin Assistant", "Carmen V. Tan", "r.cruz@company.ph", "Remove"),
            new EmployeeRecord("EMP-0772", "Patricia A. Gomez", "Legal", "Legal Counsel", "Marco D. Villanueva", "pa.gomez@company.ph", "Remove"),
            new EmployeeRecord("EMP-1005", "Eduardo G. Flores", "Procurement", "Procurement Officer", "Renata A. Lim", "eg.flores@company.ph", "Remove")
    );

    @FXML
    private void initialize() {
        employeeIdColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().employeeId()));
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        departmentColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().department()));
        positionColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().position()));
        supervisorColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().supervisor()));
        emailColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().email()));
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().status()));

        FilteredList<EmployeeRecord> filtered = new FilteredList<>(employees, employee -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue == null ? "" : newValue.trim().toLowerCase();
            filtered.setPredicate(employee -> query.isEmpty()
                    || employee.employeeId().toLowerCase().contains(query)
                    || employee.name().toLowerCase().contains(query)
                    || employee.department().toLowerCase().contains(query));
        });

        employeeTable.setItems(filtered);
        statusLabel.setText(employees.size() + " employees on record");
    }

    @FXML
    private void addEmployee() {
        statusLabel.setText("Employee add form is ready for database integration.");
        statusLabel.setStyle("-fx-text-fill: #555555;");
    }

    private record EmployeeRecord(
            String employeeId,
            String name,
            String department,
            String position,
            String supervisor,
            String email,
            String status
    ) {}
}
