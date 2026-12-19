
package Measurements;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MeasurementsController implements Initializable {

    private final Service measurementService = new Service();

    private Measurements.Model selectedMeasurement;
    private Customer.Model selectedCustomer;

    private final ObservableList<Customer.Model> allCustomers =
            FXCollections.observableArrayList();

    // =========================================
    // MAIN SCREEN FIELDS
    // =========================================

    @FXML
    private TableView<Measurements.Model> measurementTable;

    @FXML
    private TableColumn<Measurements.Model, Number> measurementIdColumn;

    @FXML
    private TableColumn<Measurements.Model, String> measurementCustomerColumn;

    @FXML
    private TableColumn<Measurements.Model, LocalDate> measurementDateColumn;

    @FXML
    private TableColumn<Measurements.Model, Number> bustColumn;

    @FXML
    private TableColumn<Measurements.Model, Number> waistColumn;

    @FXML
    private TableColumn<Measurements.Model, Number> hipColumn;

    @FXML
    private TableColumn<Measurements.Model, Number> shoulderColumn;

    @FXML
    private TableColumn<Measurements.Model, Number> sleeveColumn;

    @FXML
    private TableColumn<Measurements.Model, Measurements.Model>
            measurementActionsColumn;

    @FXML
    private TextField searchField;

    // =========================================
    // CUSTOMER SEARCH FIELDS
    // =========================================

    @FXML
    private TextField customerSearchField;

    @FXML
    private ListView<Customer.Model> customerResultsList;

    @FXML
    private Label selectedCustomerLabel;

    // =========================================
    // ADD / EDIT POPUP FIELDS
    // =========================================

    @FXML
    private DatePicker measurementDate;

    @FXML
    private TextField bustField;

    @FXML
    private TextField waistField;

    @FXML
    private TextField hipField;

    @FXML
    private TextField shoulderField;

    @FXML
    private TextField sleeveField;

    @FXML
    private TextField armholeField;

    @FXML
    private TextField neckField;

    @FXML
    private TextField lengthField;

    @FXML
    private TextArea measurementNotes;

    // =========================================
    // VIEW POPUP FIELDS
    // =========================================

    @FXML
    private Label customerNameLabel;

    @FXML
    private Label measurementIdLabel;

    @FXML
    private Label measurementDateLabel;

    @FXML
    private Label bustValueLabel;

    @FXML
    private Label waistValueLabel;

    @FXML
    private Label hipValueLabel;

    @FXML
    private Label shoulderValueLabel;

    @FXML
    private Label sleeveValueLabel;

    @FXML
    private Label armholeValueLabel;

    @FXML
    private Label neckValueLabel;

    @FXML
    private Label lengthValueLabel;

    @FXML
    private Label notesValueLabel;

    // =========================================
    // INITIALIZE
    // =========================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        if (customerSearchField != null
                && customerResultsList != null) {

            loadCustomers();
        }

        if (measurementTable != null) {

            setupTableColumns();
            loadMeasurements();
        }
    }

    // =========================================
    // LOAD CUSTOMERS AND SEARCH
    // =========================================

    private void loadCustomers() {

        try {

            Customer.Dao customerDao = new Customer.Dao();

            allCustomers.setAll(customerDao.view());

            FilteredList<Customer.Model> filteredCustomers =
                    new FilteredList<>(allCustomers, customer -> true);

            customerResultsList.setItems(filteredCustomers);

            customerResultsList.setCellFactory(list -> 
                    new javafx.scene.control.ListCell<Customer.Model>() {

                @Override
                protected void updateItem(
                        Customer.Model customer, boolean empty) {

                    super.updateItem(customer, empty);

                    if (empty || customer == null) {

                        setText(null);

                    } else {

                        setText(customer.getCustomerName()
                                + "  |  "
                                + (customer.getPhone() == null
                                        ? ""
                                        : customer.getPhone()));
                    }
                }
            });

            customerSearchField.textProperty().addListener(
                    (observable, oldText, newText) -> {

                selectedCustomer = null;

                selectedCustomerLabel.setText("No customer selected");

                customerResultsList.getSelectionModel()
                        .clearSelection();

                String keyword = newText == null
                        ? ""
                        : newText.trim().toLowerCase();

                filteredCustomers.setPredicate(customer -> {

                    if (keyword.isEmpty()) {
                        return true;
                    }

                    String name = customer.getCustomerName() == null
                            ? ""
                            : customer.getCustomerName().toLowerCase();

                    String phone = customer.getPhone() == null
                            ? ""
                            : customer.getPhone().toLowerCase();

                    return name.contains(keyword)
                            || phone.contains(keyword);
                });
                boolean hasSearchText =
        newText != null && !newText.trim().isEmpty();

boolean hasResults = !filteredCustomers.isEmpty();

customerResultsList.setVisible(hasSearchText && hasResults);
customerResultsList.setManaged(hasSearchText && hasResults);
            });

            customerResultsList.getSelectionModel()
                    .selectedItemProperty()
                    .addListener((observable, oldCustomer, newCustomer) -> {

                if (newCustomer != null) {

                    selectedCustomer = newCustomer;

                    selectedCustomerLabel.setText(
                            newCustomer.getCustomerName()
                    );
                    customerResultsList.setVisible(false);
customerResultsList.setManaged(false);
                }
            });

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to load customers: " + e.getMessage());
        }
    }

    // =========================================
    // TABLE COLUMN SETUP
    // =========================================

    private void setupTableColumns() {

        measurementIdColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getMeasurementId()));

        measurementCustomerColumn.setCellValueFactory(
                data -> new SimpleStringProperty(
                        data.getValue().getCustomerName()));

        measurementDateColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getMeasurementDate()));

        bustColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getBust()));

        waistColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getWaist()));

        hipColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getHip()));

        shoulderColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getShoulder()));

        sleeveColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getSleeve()));

        measurementActionsColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue()));

        setupMeasurementValueColumns();
        setupActionButtons();
    }

    // =========================================
    // OPTIONAL MEASUREMENT DISPLAY
    // =========================================

    private void setupMeasurementValueColumns() {

        setMeasurementCell(bustColumn);
        setMeasurementCell(waistColumn);
        setMeasurementCell(hipColumn);
        setMeasurementCell(shoulderColumn);
        setMeasurementCell(sleeveColumn);
    }

    private void setMeasurementCell(
            TableColumn<Measurements.Model, Number> column) {

        column.setCellFactory(col ->
                new TableCell<Measurements.Model, Number>() {

            @Override
            protected void updateItem(Number value, boolean empty) {

                super.updateItem(value, empty);

                if (empty || value == null
                        || value.doubleValue() <= 0) {

                    setText(empty ? null : "—");

                } else {

                    setText(String.valueOf(value.doubleValue()));
                }
            }
        });
    }

    // =========================================
    // TABLE ACTION BUTTONS
    // =========================================

    private void setupActionButtons() {

        measurementActionsColumn.setCellFactory(column -> {

            return new TableCell<Measurements.Model, Measurements.Model>() {

                private final Button viewButton = new Button("View");
                private final Button editButton = new Button("Edit");
                private final Button deleteButton = new Button("Delete");

                private final HBox actionBox =
                        new HBox(6, viewButton, editButton, deleteButton);

                {

                    actionBox.setAlignment(Pos.CENTER);

                    viewButton.setOnAction(event -> {

                        Measurements.Model model = getCurrentModel();

                        if (model != null) {
                            openViewPopup(model);
                        }
                    });

                    editButton.setOnAction(event -> {

                        Measurements.Model model = getCurrentModel();

                        if (model != null) {
                            openEditPopup(model);
                        }
                    });

                    deleteButton.setOnAction(event -> {

                        Measurements.Model model = getCurrentModel();

                        if (model != null) {
                            deleteMeasurement(model);
                        }
                    });
                }

                private Measurements.Model getCurrentModel() {

                    return getTableRow() == null
                            ? null
                            : getTableRow().getItem();
                }

                @Override
                protected void updateItem(
                        Measurements.Model model, boolean empty) {

                    super.updateItem(model, empty);

                    if (empty || model == null) {

                        setGraphic(null);

                    } else {

                        setGraphic(actionBox);
                    }
                }
            };
        });
    }

    // =========================================
    // LOAD ALL MEASUREMENTS
    // =========================================

    private void loadMeasurements() {

        try {

            List<Measurements.Model> list =
                    measurementService.getAllMeasurements();

            measurementTable.setItems(
                    FXCollections.observableArrayList(list));

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to load measurements: " + e.getMessage());
        }
    }

    // =========================================
    // ADD MEASUREMENT
    // =========================================

    @FXML
    private void handleAddMeasurement(ActionEvent event) {

        openPopup(
                "/Measurements/addMeasurement.fxml",
                "Add Measurement",
                event,
                null);
    }

    // =========================================
    // SAVE MEASUREMENT
    // =========================================

    @FXML
    private void handleSaveMeasurement(ActionEvent event) {

        try {

            Customer.Model customer = selectedCustomer;

            if (customer == null) {

                showWarning("Please select a customer from the search results.");
                return;
            }

            if (measurementDate.getValue() == null) {

                showWarning("Please select measurement date.");
                return;
            }

            Measurements.Model model = new Measurements.Model();

            model.setCustomerId(customer.getCustomerId());
            model.setCustomerName(customer.getCustomerName());

            model.setMeasurementDate(measurementDate.getValue());

            model.setBust(getNumericValue(bustField, "Bust"));
            model.setWaist(getNumericValue(waistField, "Waist"));
            model.setHip(getNumericValue(hipField, "Hip"));
            model.setShoulder(getNumericValue(shoulderField, "Shoulder"));
            model.setSleeve(getNumericValue(sleeveField, "Sleeve"));
            model.setArmhole(getNumericValue(armholeField, "Armhole"));
            model.setNeck(getNumericValue(neckField, "Neck"));
            model.setLength(getNumericValue(lengthField, "Length"));

            model.setNotes(measurementNotes.getText());

            measurementService.addMeasurement(model);

            showInformation("Measurement saved successfully.");

            closePopup(event);

        } catch (NumberFormatException e) {

            showWarning(e.getMessage());

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to save measurement: " + e.getMessage());
        }
    }

    // =========================================
    // SEARCH MEASUREMENT
    // =========================================

    @FXML
    private void handleSearch(ActionEvent event) {

        String keyword = searchField.getText();

        if (keyword == null || keyword.trim().isEmpty()) {

            loadMeasurements();
            return;
        }

        try {

            List<Measurements.Model> list =
                    measurementService.searchMeasurements(
                            keyword.trim());

            measurementTable.setItems(
                    FXCollections.observableArrayList(list));

        } catch (SQLException | ClassNotFoundException e) {

            showError("Search failed: " + e.getMessage());
        }
    }

    // =========================================
    // VIEW MEASUREMENT
    // =========================================

    private void openViewPopup(Measurements.Model model) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/Measurements/viewMeasurement.fxml"));

            Parent root = loader.load();

            MeasurementsController controller =
                    loader.getController();

            controller.setMeasurement(model);

            Stage stage = new Stage();

            stage.setTitle("Measurement Details");

            stage.initModality(Modality.APPLICATION_MODAL);

            stage.initOwner(
                    measurementTable.getScene().getWindow());

            stage.setScene(new Scene(root));

            stage.setResizable(false);
            stage.sizeToScene();
            stage.centerOnScreen();

            stage.showAndWait();

        } catch (IOException e) {

            showError("Unable to open measurement details: "
                    + e.getMessage());
        }
    }

    private void setViewDetails(Measurements.Model model) {

        customerNameLabel.setText(
                safeText(model.getCustomerName()));

        measurementIdLabel.setText(
                String.valueOf(model.getMeasurementId()));

        measurementDateLabel.setText(
                model.getMeasurementDate() == null
                        ? "Not provided"
                        : model.getMeasurementDate().toString());

        bustValueLabel.setText(formatMeasurement(model.getBust()));
        waistValueLabel.setText(formatMeasurement(model.getWaist()));
        hipValueLabel.setText(formatMeasurement(model.getHip()));
        shoulderValueLabel.setText(formatMeasurement(model.getShoulder()));
        sleeveValueLabel.setText(formatMeasurement(model.getSleeve()));
        armholeValueLabel.setText(formatMeasurement(model.getArmhole()));
        neckValueLabel.setText(formatMeasurement(model.getNeck()));
        lengthValueLabel.setText(formatMeasurement(model.getLength()));

        String notes = model.getNotes();

        notesValueLabel.setText(
                notes == null || notes.trim().isEmpty()
                        ? "No additional notes"
                        : notes);
    }

    private String formatMeasurement(double value) {

        return value > 0
                ? value + " cm"
                : "Not provided";
    }

    private String safeText(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not provided"
                : value;
    }

    // =========================================
    // EDIT MEASUREMENT
    // =========================================

    private void openEditPopup(Measurements.Model model) {

        openPopup(
                "/Measurements/editMeasurement.fxml",
                "Edit Measurement",
                null,
                model);
    }

    // =========================================
    // UPDATE MEASUREMENT
    // =========================================

    @FXML
    private void handleUpdateMeasurement(ActionEvent event) {

        try {

            if (selectedMeasurement == null) {

                showWarning("No measurement selected.");
                return;
            }

            Customer.Model customer = selectedCustomer;

            if (customer == null) {

                showWarning("Please select a customer.");
                return;
            }

            if (measurementDate.getValue() == null) {

                showWarning("Please select measurement date.");
                return;
            }

            Measurements.Model model = new Measurements.Model();

            model.setMeasurementId(
                    selectedMeasurement.getMeasurementId());

            model.setCustomerId(customer.getCustomerId());
            model.setCustomerName(customer.getCustomerName());

            model.setMeasurementDate(measurementDate.getValue());

            model.setBust(getNumericValue(bustField, "Bust"));
            model.setWaist(getNumericValue(waistField, "Waist"));
            model.setHip(getNumericValue(hipField, "Hip"));
            model.setShoulder(getNumericValue(shoulderField, "Shoulder"));
            model.setSleeve(getNumericValue(sleeveField, "Sleeve"));
            model.setArmhole(getNumericValue(armholeField, "Armhole"));
            model.setNeck(getNumericValue(neckField, "Neck"));
            model.setLength(getNumericValue(lengthField, "Length"));

            model.setNotes(measurementNotes.getText());

            measurementService.updateMeasurement(model);

            showInformation("Measurement updated successfully.");

            closePopup(event);

        } catch (NumberFormatException e) {

            showWarning(e.getMessage());

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to update measurement: " + e.getMessage());
        }
    }

    // =========================================
    // SET SELECTED MEASUREMENT
    // =========================================

    private void setMeasurement(Measurements.Model model) {

        selectedMeasurement = model;

        if (customerResultsList != null) {

            for (Customer.Model customer : allCustomers) {

                if (customer.getCustomerId() == model.getCustomerId()) {

                    // Set search text first. Its listener clears selection.
                    customerSearchField.setText(
                            customer.getCustomerName());

                    // Restore selected customer after setting search text.
                    selectedCustomer = customer;

                    customerResultsList.getSelectionModel()
                            .select(customer);

                    selectedCustomerLabel.setText(
                            customer.getCustomerName());

                    break;
                }
            }

            measurementDate.setValue(model.getMeasurementDate());

            setFieldValue(bustField, model.getBust());
            setFieldValue(waistField, model.getWaist());
            setFieldValue(hipField, model.getHip());
            setFieldValue(shoulderField, model.getShoulder());
            setFieldValue(sleeveField, model.getSleeve());
            setFieldValue(armholeField, model.getArmhole());
            setFieldValue(neckField, model.getNeck());
            setFieldValue(lengthField, model.getLength());

            measurementNotes.setText(
                    model.getNotes() == null
                            ? ""
                            : model.getNotes());
        }

        if (customerNameLabel != null) {
            setViewDetails(model);
        }
    }

    private void setFieldValue(TextField field, double value) {

        field.setText(
                value > 0
                        ? String.valueOf(value)
                        : "");
    }

    // =========================================
    // DELETE MEASUREMENT
    // =========================================

    private void deleteMeasurement(Measurements.Model model) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Measurement");
        alert.setHeaderText("Delete Measurement?");

        alert.setContentText(
                "Are you sure you want to delete measurement ID "
                + model.getMeasurementId() + "?");

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    measurementService.deleteMeasurement(
                            model.getMeasurementId());

                    showInformation("Measurement deleted successfully.");

                    loadMeasurements();

                } catch (SQLException e) {

                    if ("23503".equals(e.getSQLState())) {

                        showWarning(
                                "This measurement is linked to a tailoring "
                                + "task and cannot be deleted.");

                    } else {

                        showError(
                                "Unable to delete measurement: "
                                + e.getMessage());
                    }

                } catch (ClassNotFoundException e) {

                    showError(
                            "Database driver error: " + e.getMessage());
                }
            }
        });
    }

    // =========================================
    // COMMON POPUP
    // =========================================

    private void openPopup(
            String fxmlPath,
            String title,
            ActionEvent event,
            Measurements.Model model) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath));

            Parent root = loader.load();

            MeasurementsController controller =
                    loader.getController();

            if (model != null) {
                controller.setMeasurement(model);
            }

            Stage stage = new Stage();

            stage.setTitle(title);

            stage.initModality(Modality.APPLICATION_MODAL);

            if (event != null) {

                stage.initOwner(
                        ((Node) event.getSource())
                                .getScene()
                                .getWindow());

            } else {

                stage.initOwner(
                        measurementTable.getScene().getWindow());
            }

            stage.setScene(new Scene(root));

            stage.setResizable(false);
            stage.sizeToScene();
            stage.centerOnScreen();

            stage.showAndWait();

            loadMeasurements();

        } catch (IOException e) {

            showError("Unable to open popup: " + e.getMessage());
        }
    }

    // =========================================
    // NUMERIC VALIDATION
    // =========================================

    private double getNumericValue(
            TextField field, String fieldName) {

        String value = field.getText();

        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }

        value = value.trim();

        try {

            double number = Double.parseDouble(value);

            if (!Double.isFinite(number) || number < 0) {

                throw new NumberFormatException(
                        fieldName
                        + " must be a valid non-negative number.");
            }

            return number;

        } catch (NumberFormatException e) {

            if (e.getMessage() != null
                    && e.getMessage().contains(fieldName)) {

                throw e;
            }

            throw new NumberFormatException(
                    "Enter a valid number for " + fieldName + ".");
        }
    }

    // =========================================
    // CANCEL / CLOSE POPUP
    // =========================================

    @FXML
    private void handleCancel(ActionEvent event) {

        closePopup(event);
    }

    private void closePopup(ActionEvent event) {

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        stage.close();
    }

    // =========================================
    // ALERT METHODS
    // =========================================

    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Validation");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // =========================================
    // SIDEBAR NAVIGATION
    // =========================================

    @FXML
    private void handleLogout(ActionEvent event) throws IOException {

        navigate(event, "/botique/FXMLDocument.fxml", "Login");
    }

    @FXML
    private void handleCustomers(ActionEvent event) throws IOException {

        navigate(event, "/Customer/customer.fxml", "Customer");
    }

    @FXML
    private void handleDashboard(ActionEvent event) throws IOException {

        navigate(event, "/Dashboard/dash.fxml", "Dashboard");
    }

    @FXML
    private void handleTailoring(ActionEvent event) throws IOException {

        navigate(event, "/Tailoring/tailoring.fxml", "Tailoring");
    }

    @FXML
    private void handleInventory(ActionEvent event) throws IOException {

        navigate(event, "/Inventory/Inventory.fxml", "Inventory");
    }

    @FXML
    private void handleOrders(ActionEvent event) throws IOException {

        navigate(event, "/Orders/orders.fxml", "Orders");
    }

    @FXML
    private void handleBilling(ActionEvent event) throws IOException {

        navigate(event, "/Billing/billing.fxml", "Billing");
    }

    @FXML
    private void handleReports(ActionEvent event) throws IOException {

        navigate(event, "/Reports/reports.fxml", "Reports");
    }

    @FXML
    private void handleSettings(ActionEvent event) throws IOException {

        navigate(event, "/Settings/settings.fxml", "Settings");
    }

    // =========================================
    // COMMON NAVIGATION METHOD
    // =========================================

    private void navigate(
            ActionEvent event,
            String fxmlPath,
            String title) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource(fxmlPath));

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }
}
