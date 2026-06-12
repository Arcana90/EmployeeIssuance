package backend.employee;

import backend.auth.SessionActiveGuard;
import backend.validation.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * JavaFX controller for {@code /fxml/employee.fxml}.
 *
 * <p>Wires:
 * <ul>
 *   <li>A {@link TableView} that displays all active employees.</li>
 *   <li>Registration and update forms that submit through {@link EmployeeService}.</li>
 *   <li>Status change and archive buttons tied to the selected table row.</li>
 * </ul>
 *
 * <p>Every action begins with an implicit session-guard check via the service layer.
 * If the session is invalid, the service propagates a {@link SecurityException},
 * which is caught here and shows a user-facing alert (the guard itself also schedules
 * a redirect to the lock screen).
 */
public final class EmployeeController implements Initializable {

    private static final Logger LOG = Logger.getLogger(EmployeeController.class.getName());

    // ── FXML bindings ─────────────────────────────────────────────────────────

    @FXML private TableView<EmployeeDTO>          employeeTable;
    @FXML private TableColumn<EmployeeDTO, String> colId;
    @FXML private TableColumn<EmployeeDTO, String> colFirstName;
    @FXML private TableColumn<EmployeeDTO, String> colLastName;
    @FXML private TableColumn<EmployeeDTO, String> colDepartment;
    @FXML private TableColumn<EmployeeDTO, String> colStatus;

    @FXML private TextField  idField;
    @FXML private TextField  firstNameField;
    @FXML private TextField  lastNameField;
    @FXML private TextField  departmentField;
    @FXML private ComboBox<EmployeeStatus> statusCombo;

    @FXML private Button     registerButton;
    @FXML private Button     updateButton;
    @FXML private Button     archiveButton;
    @FXML private Button     refreshButton;

    @FXML private Label      formErrorLabel;
    @FXML private Label      idErrorLabel;
    @FXML private Label      firstNameErrorLabel;
    @FXML private Label      lastNameErrorLabel;
    @FXML private Label      departmentErrorLabel;

    // ── State ─────────────────────────────────────────────────────────────────

    private final ObservableList<EmployeeDTO> tableData = FXCollections.observableArrayList();
    private final EmployeeService service = EmployeeService.getInstance();

    // ── Initializable ─────────────────────────────────────────────────────────

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configureTableColumns();
        statusCombo.setItems(FXCollections.observableArrayList(EmployeeStatus.values()));
        statusCombo.getSelectionModel().selectFirst();
        employeeTable.setItems(tableData);

        // Populate form when a table row is selected
        employeeTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) populateFormFromSelection(newVal);
                });

        // Disable update/archive when nothing is selected
        updateButton.disableProperty().bind(
                employeeTable.getSelectionModel().selectedItemProperty().isNull());
        archiveButton.disableProperty().bind(
                employeeTable.getSelectionModel().selectedItemProperty().isNull());

        loadEmployees();
    }

    // ── FXML event handlers ───────────────────────────────────────────────────

    @FXML
    private void onRegisterButtonPressed() {
        clearErrors();
        EmployeeDTO dto = buildDTOFromForm();
        if (dto == null) return;

        try {
            service.registerEmployee(dto, getWindow());
            showSuccess("Employee " + dto.getEmployeeId() + " registered successfully.");
            clearForm();
            loadEmployees();
        } catch (ValidationException e) {
            displayFieldErrors(e);
        } catch (SecurityException e) {
            showFormError("Session expired. Please log in again.");
        } catch (Exception e) {
            LOG.severe("Register error: " + e.getMessage());
            showFormError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdateButtonPressed() {
        clearErrors();
        EmployeeDTO selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        EmployeeDTO dto = buildDTOFromForm();
        if (dto == null) return;

        try {
            service.updateEmployee(dto, getWindow());
            showSuccess("Employee " + dto.getEmployeeId() + " updated successfully.");
            loadEmployees();
        } catch (ValidationException e) {
            displayFieldErrors(e);
        } catch (SecurityException e) {
            showFormError("Session expired. Please log in again.");
        } catch (Exception e) {
            LOG.severe("Update error: " + e.getMessage());
            showFormError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onArchiveButtonPressed() {
        clearErrors();
        EmployeeDTO selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Archive employee " + selected.getFullName() + " (" + selected.getEmployeeId()
                        + ")?\nThis action cannot be undone from the UI.",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Archive");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                service.archiveEmployee(selected.getEmployeeId(), getWindow());
                showSuccess("Employee " + selected.getEmployeeId() + " archived.");
                clearForm();
                loadEmployees();
            } catch (SecurityException e) {
                showFormError("Session expired. Please log in again.");
            } catch (Exception e) {
                LOG.severe("Archive error: " + e.getMessage());
                showFormError("Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onRefreshButtonPressed() {
        clearErrors();
        loadEmployees();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void configureTableColumns() {
        colId.setCellValueFactory(
                cd -> new SimpleStringProperty(cd.getValue().getEmployeeId()));
        colFirstName.setCellValueFactory(
                cd -> new SimpleStringProperty(cd.getValue().getFirstName()));
        colLastName.setCellValueFactory(
                cd -> new SimpleStringProperty(cd.getValue().getLastName()));
        colDepartment.setCellValueFactory(
                cd -> new SimpleStringProperty(cd.getValue().getDepartment()));
        colStatus.setCellValueFactory(
                cd -> new SimpleStringProperty(cd.getValue().getStatus().name()));
    }

    private void loadEmployees() {
        try {
            List<EmployeeDTO> all = service.listAllActive(getWindow());
            tableData.setAll(all);
        } catch (SecurityException e) {
            showFormError("Session expired. Please log in again.");
        } catch (Exception e) {
            LOG.severe("Failed to load employees: " + e.getMessage());
            showFormError("Could not load employee list: " + e.getMessage());
        }
    }

    private void populateFormFromSelection(EmployeeDTO dto) {
        idField.setText(dto.getEmployeeId());
        idField.setEditable(false); // ID is immutable after creation
        firstNameField.setText(dto.getFirstName());
        lastNameField.setText(dto.getLastName());
        departmentField.setText(dto.getDepartment());
        statusCombo.getSelectionModel().select(dto.getStatus());
    }

    /** Builds a DTO from the current form values. Returns {@code null} if status is unset. */
    private EmployeeDTO buildDTOFromForm() {
        String id         = idField.getText().strip().toUpperCase();
        String firstName  = firstNameField.getText().strip();
        String lastName   = lastNameField.getText().strip();
        String department = departmentField.getText().strip();
        EmployeeStatus status = statusCombo.getSelectionModel().getSelectedItem();

        if (status == null) {
            showFormError("Please select a status.");
            return null;
        }
        return EmployeeDTO.forInsert(id, firstName, lastName, department, status);
    }

    private void displayFieldErrors(ValidationException ex) {
        ex.getFieldErrors().forEach((field, msg) -> {
            switch (field) {
                case EmployeeValidator.FIELD_EMPLOYEE_ID -> {
                    idErrorLabel.setText(msg);
                    idErrorLabel.setVisible(true);
                    idField.getStyleClass().add("field-error");
                }
                case EmployeeValidator.FIELD_FIRST_NAME -> {
                    firstNameErrorLabel.setText(msg);
                    firstNameErrorLabel.setVisible(true);
                    firstNameField.getStyleClass().add("field-error");
                }
                case EmployeeValidator.FIELD_LAST_NAME -> {
                    lastNameErrorLabel.setText(msg);
                    lastNameErrorLabel.setVisible(true);
                    lastNameField.getStyleClass().add("field-error");
                }
                case EmployeeValidator.FIELD_DEPARTMENT -> {
                    departmentErrorLabel.setText(msg);
                    departmentErrorLabel.setVisible(true);
                    departmentField.getStyleClass().add("field-error");
                }
                default -> showFormError(msg);
            }
        });
    }

    private void showFormError(String message) {
        formErrorLabel.setText(message);
        formErrorLabel.setTextFill(Color.RED);
        formErrorLabel.setVisible(true);
    }

    private void showSuccess(String message) {
        formErrorLabel.setText(message);
        formErrorLabel.setTextFill(Color.GREEN);
        formErrorLabel.setVisible(true);
    }

    private void clearErrors() {
        formErrorLabel.setText("");
        formErrorLabel.setVisible(false);
        idErrorLabel.setText("");
        idErrorLabel.setVisible(false);
        firstNameErrorLabel.setText("");
        firstNameErrorLabel.setVisible(false);
        lastNameErrorLabel.setText("");
        lastNameErrorLabel.setVisible(false);
        departmentErrorLabel.setText("");
        departmentErrorLabel.setVisible(false);
        idField.getStyleClass().remove("field-error");
        firstNameField.getStyleClass().remove("field-error");
        lastNameField.getStyleClass().remove("field-error");
        departmentField.getStyleClass().remove("field-error");
    }

    private void clearForm() {
        idField.clear();
        idField.setEditable(true);
        firstNameField.clear();
        lastNameField.clear();
        departmentField.clear();
        statusCombo.getSelectionModel().selectFirst();
        employeeTable.getSelectionModel().clearSelection();
    }

    private javafx.stage.Window getWindow() {
        return registerButton.getScene().getWindow();
    }
}
