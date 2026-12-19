
package Tailoring;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class TailoringController implements Initializable {

    private final Service service = new Service();

    private FilteredList<Model> filteredTasks;

    // CUSTOMER AND TAILOR DATA

    private ObservableList<Customer.Model> allCustomers;
    private ObservableList<Model> allTailors;

    private FilteredList<Customer.Model> filteredCustomers;

    private Customer.Model selectedCustomer;

    private boolean updatingCustomerSearch = false;

    // MANAGE TAILORS DATA

    private ObservableList<Model> allManagedTailors;
    private FilteredList<Model> filteredManagedTailors;

    // MAIN SCREEN FIELDS

    @FXML private Label totalTasksLabel;
    @FXML private Label pendingTasksLabel;
    @FXML private Label inProgressTasksLabel;
    @FXML private Label completedTasksLabel;
    @FXML private Label tailoringFooterLabel;

    @FXML private TextField tailoringSearchField;

    @FXML private TableView<Model> tailoringTable;

    @FXML private TableColumn<Model, Integer> taskIdColumn;
    @FXML private TableColumn<Model, Integer> orderIdColumn;
    @FXML private TableColumn<Model, String> customerNameColumn;
    @FXML private TableColumn<Model, String> garmentTypeColumn;
    @FXML private TableColumn<Model, String> assignedTailorColumn;
    @FXML private TableColumn<Model, LocalDate> startDateColumn;
    @FXML private TableColumn<Model, LocalDate> deliveryDateColumn;
    @FXML private TableColumn<Model, String> workStatusColumn;
    @FXML private TableColumn<Model, Void> tailoringActionsColumn;

    @FXML private Button logoutButton;
    @FXML private Button searchTailoringButton;
    @FXML private Button addTailoringButton;

    // ADD / EDIT POPUP FIELDS

    @FXML private TextField taskIdField;

    @FXML private TextField customerSearchField;
    @FXML private ListView<Customer.Model> customerResultsList;
    @FXML private Label selectedCustomerLabel;

    @FXML private ComboBox<Model> orderComboBox;
    @FXML private TextField customerNameField;

    @FXML private ComboBox<Measurements.Model> measurementComboBox;

    @FXML private ComboBox<String> garmentTypeComboBox;
    @FXML private ComboBox<Model> tailorComboBox;

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker deliveryDatePicker;

    @FXML private ComboBox<String> workStatusComboBox;
    @FXML private TextArea workNotesArea;

    @FXML private Button cancelTailoringButton;
    @FXML private Button saveTailoringButton;
    @FXML private Button updateTailoringButton;

    // VIEW POPUP FIELDS

    @FXML private Label taskIdLabel;
    @FXML private Label orderIdLabel;
    @FXML private Label customerNameLabel;
    @FXML private Label garmentTypeLabel;
    @FXML private Label assignedTailorLabel;
    @FXML private Label startDateLabel;
    @FXML private Label deliveryDateLabel;
    @FXML private Label workStatusLabel;
    @FXML private Label workNotesLabel;

    @FXML private Button closeTailoringButton;

    // MANAGE TAILORS POPUP FIELDS

    @FXML private TextField tailorNameField;
    @FXML private TextField tailorPhoneField;
    @FXML private TextField searchTailorField;

    @FXML private TableView<Model> tailorsTable;

    @FXML private TableColumn<Model, Integer> tailorIdColumn;
    @FXML private TableColumn<Model, String> tailorNameColumn;
    @FXML private TableColumn<Model, String> tailorPhoneColumn;
    @FXML private TableColumn<Model, String> tailorStatusColumn;

    @FXML private Button saveTailorButton;
    @FXML private Button updateTailorButton;
    @FXML private Button clearTailorButton;
    @FXML private Button activateTailorButton;
    @FXML private Button deactivateTailorButton;
    @FXML private Button closeTailorButton;

    // INITIALIZE

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        if (tailoringTable != null) {
            configureTableColumns();
            loadTailoringTasks();
        }

        if (customerSearchField != null
                && customerResultsList != null
                && orderComboBox != null
                && measurementComboBox != null
                && tailorComboBox != null) {

            configureTailoringComboBoxes();
            loadCustomersAndTailors();
            configureCustomerSearch();
        }

        if (tailorsTable != null) {
            configureManageTailorsTable();
            loadManagedTailors();
            configureTailorSearch();
            configureTailorTableSelection();
            updateTailorActionButtons(null);
        }
    }

    // MAIN TABLE COLUMNS

    private void configureTableColumns() {

        taskIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("taskId"));

        orderIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderId"));

        customerNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName"));

        garmentTypeColumn.setCellValueFactory(
                new PropertyValueFactory<>("garmentType"));

        assignedTailorColumn.setCellValueFactory(
                new PropertyValueFactory<>("tailorName"));

        startDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("startDate"));

        deliveryDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("deliveryDate"));

        workStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("workStatus"));

        configureActionsColumn();
    }

    // TABLE ACTIONS

    private void configureActionsColumn() {

        tailoringActionsColumn.setCellFactory(column ->

            new TableCell<Model, Void>() {

                private final Button viewButton = new Button("View");
                private final Button editButton = new Button("Edit");
                private final Button deleteButton = new Button("Delete");

                {
                    viewButton.setOnAction(event -> {
                        Model selected = getTableView()
                                .getItems().get(getIndex());
                        openViewPopup(selected);
                    });

                    editButton.setOnAction(event -> {
                        Model selected = getTableView()
                                .getItems().get(getIndex());
                        openEditPopup(selected);
                    });

                    deleteButton.setOnAction(event -> {
                        Model selected = getTableView()
                                .getItems().get(getIndex());
                        deleteTask(selected);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(new HBox(
                                6, viewButton, editButton, deleteButton
                        ));
                    }
                }
            }
        );
    }

    // DELETE TASK

    private void deleteTask(Model model) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Tailoring Task");
        confirmation.setHeaderText(
                "Delete Task ID: " + model.getTaskId());
        confirmation.setContentText(
                "Are you sure you want to delete this tailoring task?");

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    service.deleteTailoringTask(model.getTaskId());

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Tailoring task deleted successfully.");

                    loadTailoringTasks();

                } catch (ClassNotFoundException | SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR,
                            "Delete Error", e.getMessage());
                }
            }
        });
    }

    // OPEN EDIT POPUP

    private void openEditPopup(Model selectedTask) {

        try {
            URL location = getClass().getResource(
                    "/Tailoring/editTailoring.fxml");

            if (location == null) {
                throw new IOException("Edit FXML not found.");
            }

            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();

            TailoringController controller = loader.getController();
            controller.setTaskForEdit(selectedTask);

            Stage popup = new Stage();
            popup.setTitle("Edit Tailoring Task");
            popup.initOwner(tailoringTable.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.showAndWait();

            loadTailoringTasks();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    "Edit Error", e.getMessage());
        }
    }

    // OPEN VIEW POPUP

    private void openViewPopup(Model selectedTask) {

        try {
            URL location = getClass().getResource(
                    "/Tailoring/viewTailoring.fxml");

            if (location == null) {
                throw new IOException("View FXML not found.");
            }

            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();

            TailoringController controller = loader.getController();
            controller.setTaskForView(selectedTask);

            Stage popup = new Stage();
            popup.setTitle("View Tailoring Details");
            popup.initOwner(tailoringTable.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    "View Error", e.getMessage());
        }
    }

    // SET VIEW DETAILS

    public void setTaskForView(Model model) {

        taskIdLabel.setText(String.valueOf(model.getTaskId()));
        orderIdLabel.setText(String.valueOf(model.getOrderId()));

        customerNameLabel.setText(
                model.getCustomerName() == null ? "" : model.getCustomerName());

        garmentTypeLabel.setText(
                model.getGarmentType() == null ? "" : model.getGarmentType());

        assignedTailorLabel.setText(
                model.getTailorName() == null ? "" : model.getTailorName());

        startDateLabel.setText(
                model.getStartDate() == null ? "" : model.getStartDate().toString());

        deliveryDateLabel.setText(
                model.getDeliveryDate() == null ? "" : model.getDeliveryDate().toString());

        workStatusLabel.setText(
                model.getWorkStatus() == null ? "" : model.getWorkStatus());

        workNotesLabel.setText(
                model.getWorkNotes() == null ? "No notes" : model.getWorkNotes());
    }

    // SET EDIT DETAILS

    public void setTaskForEdit(Model model) {

        taskIdField.setText(String.valueOf(model.getTaskId()));

        Customer.Model customer = null;

        if (allCustomers != null) {
            for (Customer.Model item : allCustomers) {
                if (item.getCustomerId() == model.getCustomerId()) {
                    customer = item;
                    break;
                }
            }
        }

        if (customer != null) {

            updatingCustomerSearch = true;
            customerSearchField.setText(customer.getCustomerName());
            updatingCustomerSearch = false;

            selectedCustomer = customer;

            selectedCustomerLabel.setText(
                    "Selected: " + customer.getCustomerName());

            customerResultsList.setVisible(false);
            customerResultsList.setManaged(false);

            loadCustomerRelatedData(customer);

        } else {
            showAlert(Alert.AlertType.WARNING,
                    "Customer Not Found",
                    "The original customer could not be found.");
        }

        for (Model order : orderComboBox.getItems()) {
            if (order.getOrderId() == model.getOrderId()) {
                orderComboBox.setValue(order);
                break;
            }
        }

        for (Measurements.Model measurement : measurementComboBox.getItems()) {
            if (measurement.getMeasurementId() == model.getMeasurementId()) {
                measurementComboBox.setValue(measurement);
                break;
            }
        }

        customerNameField.setText(
                model.getCustomerName() == null ? "" : model.getCustomerName());

        garmentTypeComboBox.setValue(model.getGarmentType());

        // SELECT EXISTING ACTIVE TAILOR

        tailorComboBox.setValue(null);

        if (allTailors != null) {
            for (Model tailor : allTailors) {
                if (tailor.getTailorId() == model.getTailorId()) {
                    tailorComboBox.setValue(tailor);
                    break;
                }
            }
        }

        startDatePicker.setValue(model.getStartDate());
        deliveryDatePicker.setValue(model.getDeliveryDate());
        workStatusComboBox.setValue(model.getWorkStatus());

        workNotesArea.setText(
                model.getWorkNotes() == null ? "" : model.getWorkNotes());
    }

    // LOAD TAILORING TASKS

    private void loadTailoringTasks() {

        try {
            List<Model> tasks = service.getAllTailoringTasks();

            filteredTasks = new FilteredList<>(
                    FXCollections.observableArrayList(tasks),
                    task -> true);

            tailoringTable.setItems(filteredTasks);

            updateTaskSummary(tasks);
            updateSearchFooter();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load tailoring tasks.\n" + e.getMessage());
        }
    }

    // SEARCH FOOTER

    private void updateSearchFooter() {

        if (tailoringFooterLabel != null && filteredTasks != null) {
            tailoringFooterLabel.setText(
                    "Showing " + filteredTasks.size()
                    + " of " + filteredTasks.getSource().size()
                    + " tailoring tasks");
        }
    }

    // SUMMARY COUNTS

    private void updateTaskSummary(List<Model> tasks) {

        int total = tasks.size();
        int pending = 0;
        int inProgress = 0;
        int completed = 0;

        for (Model model : tasks) {

            String status = model.getWorkStatus();

            if (status == null) {
                continue;
            }

            if (status.equalsIgnoreCase("Pending")) {
                pending++;
            } else if (status.equalsIgnoreCase("In Progress")) {
                inProgress++;
            } else if (status.equalsIgnoreCase("Completed")) {
                completed++;
            }
        }

        if (totalTasksLabel != null) {
            totalTasksLabel.setText(String.valueOf(total));
        }

        if (pendingTasksLabel != null) {
            pendingTasksLabel.setText(String.valueOf(pending));
        }

        if (inProgressTasksLabel != null) {
            inProgressTasksLabel.setText(String.valueOf(inProgress));
        }

        if (completedTasksLabel != null) {
            completedTasksLabel.setText(String.valueOf(completed));
        }
    }

    // LOAD CUSTOMERS AND ACTIVE TAILORS

    private void loadCustomersAndTailors() {

        try {
            allCustomers = FXCollections.observableArrayList(
                    service.getAllCustomers());

            filteredCustomers = new FilteredList<>(
                    allCustomers,
                    customer -> false);

            customerResultsList.setItems(filteredCustomers);

            customerResultsList.setCellFactory(list ->
                    new ListCell<Customer.Model>() {

                @Override
                protected void updateItem(Customer.Model customer, boolean empty) {
                    super.updateItem(customer, empty);

                    if (empty || customer == null) {
                        setText(null);
                    } else {
                        String phone = customer.getPhone() == null
                                ? "" : customer.getPhone();

                        setText(customer.getCustomerName() + " - " + phone);
                    }
                }
            });

            customerResultsList.setVisible(false);
            customerResultsList.setManaged(false);

            // NORMAL NON-EDITABLE TAILOR COMBOBOX

            allTailors = FXCollections.observableArrayList(
                    service.getActiveTailors());

            tailorComboBox.setEditable(false);
            tailorComboBox.setItems(allTailors);

            tailorComboBox.setConverter(new StringConverter<Model>() {

                @Override
                public String toString(Model tailor) {
                    return tailor == null ? "" : tailor.getTailorName();
                }

                @Override
                public Model fromString(String value) {
                    return null;
                }
            });

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load customers and tailors.\n" + e.getMessage());
        }
    }

    // CUSTOMER SEARCH

    private void configureCustomerSearch() {

        customerSearchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

            if (updatingCustomerSearch) {
                return;
            }

            selectedCustomer = null;
            selectedCustomerLabel.setText("No customer selected");

            loadCustomerRelatedData(null);

            String keyword = newValue == null
                    ? ""
                    : newValue.trim().toLowerCase(Locale.ROOT);

            filteredCustomers.setPredicate(customer -> {

                if (keyword.isEmpty()) {
                    return false;
                }

                String name = customer.getCustomerName() == null
                        ? ""
                        : customer.getCustomerName().toLowerCase(Locale.ROOT);

                String phone = customer.getPhone() == null
                        ? ""
                        : customer.getPhone().toLowerCase(Locale.ROOT);

                return name.contains(keyword) || phone.contains(keyword);
            });

            boolean showResults = !keyword.isEmpty()
                    && !filteredCustomers.isEmpty();

            customerResultsList.setVisible(showResults);
            customerResultsList.setManaged(showResults);
        });

        customerResultsList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldCustomer, newCustomer) -> {

            if (newCustomer == null) {
                return;
            }

            updatingCustomerSearch = true;
            customerSearchField.setText(newCustomer.getCustomerName());
            updatingCustomerSearch = false;

            selectedCustomer = newCustomer;

            selectedCustomerLabel.setText(
                    "Selected: " + newCustomer.getCustomerName());

            customerResultsList.setVisible(false);
            customerResultsList.setManaged(false);

            loadCustomerRelatedData(newCustomer);
        });
    }

    // LOAD CUSTOMER ORDERS AND MEASUREMENTS

    private void loadCustomerRelatedData(Customer.Model customer) {

        if (orderComboBox == null
                || measurementComboBox == null
                || customerNameField == null) {
            return;
        }

        orderComboBox.getItems().clear();
        orderComboBox.setValue(null);

        measurementComboBox.getItems().clear();
        measurementComboBox.setValue(null);

        customerNameField.clear();

        if (customer == null) {
            return;
        }

        customerNameField.setText(customer.getCustomerName());

        try {
            List<Model> orders = service.getOrdersByCustomerId(
                    customer.getCustomerId());

            orderComboBox.setItems(
                    FXCollections.observableArrayList(orders));

            orderComboBox.setConverter(new StringConverter<Model>() {

                @Override
                public String toString(Model model) {
                    return model == null
                            ? "" : String.valueOf(model.getOrderId());
                }

                @Override
                public Model fromString(String value) {
                    return null;
                }
            });

            List<Measurements.Model> measurements =
                    service.getMeasurementsByCustomerId(
                            customer.getCustomerId());

            measurementComboBox.setItems(
                    FXCollections.observableArrayList(measurements));

            measurementComboBox.setConverter(
                    new StringConverter<Measurements.Model>() {

                @Override
                public String toString(Measurements.Model measurement) {

                    if (measurement == null) {
                        return "";
                    }

                    String date = measurement.getMeasurementDate() == null
                            ? "Date not available"
                            : measurement.getMeasurementDate().toString();

                    return "Measurement #"
                            + measurement.getMeasurementId()
                            + " - " + date;
                }

                @Override
                public Measurements.Model fromString(String value) {
                    return null;
                }
            });

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load this customer's orders and measurements.\n"
                    + e.getMessage());
        }
    }

    // GARMENT TYPE AND WORK STATUS

    private void configureTailoringComboBoxes() {

        garmentTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Blouse",
                        "Chudidar",
                        "Kurti",
                        "Saree",
                        "Gown",
                        "Lehenga",
                        "Other"));

        workStatusComboBox.setItems(
                FXCollections.observableArrayList(
                        "Pending",
                        "In Progress",
                        "Completed"));
    }

    // MAIN TABLE SEARCH

    @FXML
    private void handleSearch(ActionEvent event) {

        if (filteredTasks == null || tailoringSearchField == null) {
            return;
        }

        String keyword = tailoringSearchField.getText()
                .trim().toLowerCase(Locale.ROOT);

        filteredTasks.setPredicate(task -> {

            if (keyword.isEmpty()) {
                return true;
            }

            return String.valueOf(task.getTaskId()).contains(keyword)
                    || String.valueOf(task.getOrderId()).contains(keyword)
                    || (task.getCustomerName() != null
                    && task.getCustomerName().toLowerCase(Locale.ROOT).contains(keyword))
                    || (task.getGarmentType() != null
                    && task.getGarmentType().toLowerCase(Locale.ROOT).contains(keyword))
                    || (task.getTailorName() != null
                    && task.getTailorName().toLowerCase(Locale.ROOT).contains(keyword))
                    || (task.getWorkStatus() != null
                    && task.getWorkStatus().toLowerCase(Locale.ROOT).contains(keyword));
        });

        updateSearchFooter();
    }

    // MANAGE TAILORS TABLE

    private void configureManageTailorsTable() {

        tailorIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("tailorId"));

        tailorNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("tailorName"));

        tailorPhoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        tailorStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        tailorsTable.setPlaceholder(
                new Label("No tailors available."));
    }

    // LOAD ALL MANAGED TAILORS

    private void loadManagedTailors() {

        try {
            List<Model> tailors = service.getAllTailors();

            allManagedTailors = FXCollections.observableArrayList(tailors);

            filteredManagedTailors = new FilteredList<>(
                    allManagedTailors,
                    tailor -> true);

            tailorsTable.setItems(filteredManagedTailors);

            updateTailorActionButtons(
                    tailorsTable.getSelectionModel().getSelectedItem());

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load tailors.\n" + e.getMessage());
        }
    }

    // SEARCH TAILORS

    private void configureTailorSearch() {

        if (searchTailorField == null) {
            return;
        }

        searchTailorField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

            if (filteredManagedTailors == null) {
                return;
            }

            String keyword = newValue == null
                    ? ""
                    : newValue.trim().toLowerCase(Locale.ROOT);

            filteredManagedTailors.setPredicate(tailor -> {

                if (keyword.isEmpty()) {
                    return true;
                }

                String name = tailor.getTailorName() == null
                        ? ""
                        : tailor.getTailorName().toLowerCase(Locale.ROOT);

                String phone = tailor.getPhone() == null
                        ? ""
                        : tailor.getPhone().toLowerCase(Locale.ROOT);

                String id = String.valueOf(tailor.getTailorId());

                String status = tailor.getStatus() == null
                        ? ""
                        : tailor.getStatus().toLowerCase(Locale.ROOT);

                return name.contains(keyword)
                        || phone.contains(keyword)
                        || id.contains(keyword)
                        || status.contains(keyword);
            });
        });
    }

    // TAILOR TABLE ROW SELECTION

    private void configureTailorTableSelection() {

        tailorsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldTailor, newTailor) -> {

            if (newTailor != null) {
                populateTailorFields(newTailor);
            } else {
                clearTailorFieldsOnly();
            }

            updateTailorActionButtons(newTailor);
        });
    }

    // POPULATE SELECTED TAILOR

    private void populateTailorFields(Model model) {

        if (model == null) {
            return;
        }

        tailorNameField.setText(
                model.getTailorName() == null ? "" : model.getTailorName());

        tailorPhoneField.setText(
                model.getPhone() == null ? "" : model.getPhone());
    }

    // ACTIVATE / DEACTIVATE BUTTON STATES

    private void updateTailorActionButtons(Model selectedTailor) {

        if (activateTailorButton == null
                || deactivateTailorButton == null) {
            return;
        }

        if (selectedTailor == null) {
            activateTailorButton.setDisable(true);
            deactivateTailorButton.setDisable(true);
            return;
        }

        boolean active = "Active".equalsIgnoreCase(
                selectedTailor.getStatus());

        activateTailorButton.setDisable(active);
        deactivateTailorButton.setDisable(!active);
    }

    // SAVE NEW TAILOR

    @FXML
    private void handleSaveTailor(ActionEvent event) {

        if (!validateTailorDetails()) {
            return;
        }

        try {
            Model model = new Model();

            model.setTailorName(tailorNameField.getText().trim());

            String phone = tailorPhoneField.getText().trim();
            model.setPhone(phone.isEmpty() ? null : phone);

            service.saveTailor(model);

            showAlert(Alert.AlertType.INFORMATION,
                    "Success",
                    "Tailor added successfully.");

            loadManagedTailors();
            clearTailorFields();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Save Error",
                    "Unable to save tailor.\n" + e.getMessage());
        }
    }

    // UPDATE SELECTED TAILOR

    @FXML
    private void handleUpdateTailor(ActionEvent event) {

        Model selectedTailor = tailorsTable.getSelectionModel()
                .getSelectedItem();

        if (selectedTailor == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Select Tailor",
                    "Please select a tailor from the table.");
            return;
        }

        if (!validateTailorDetails()) {
            return;
        }

        try {
            Model model = new Model();

            model.setTailorId(selectedTailor.getTailorId());
            model.setTailorName(tailorNameField.getText().trim());

            String phone = tailorPhoneField.getText().trim();
            model.setPhone(phone.isEmpty() ? null : phone);

            service.updateTailor(model);

            showAlert(Alert.AlertType.INFORMATION,
                    "Success",
                    "Tailor details updated successfully.");

            loadManagedTailors();
            clearTailorFields();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Update Error",
                    "Unable to update tailor.\n" + e.getMessage());
        }
    }

    // VALIDATE TAILOR DETAILS

    private boolean validateTailorDetails() {

        String name = tailorNameField.getText() == null
                ? "" : tailorNameField.getText().trim();

        String phone = tailorPhoneField.getText() == null
                ? "" : tailorPhoneField.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please enter tailor name.");

            tailorNameField.requestFocus();
            return false;
        }

        if (!phone.isEmpty() && !phone.matches("[0-9]{10}")) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Phone",
                    "Please enter a valid 10-digit phone number.");

            tailorPhoneField.requestFocus();
            return false;
        }

        return true;
    }

    // CLEAR BUTTON

    @FXML
    private void handleClear(ActionEvent event) {
        clearTailorFields();
    }

    private void clearTailorFields() {

        clearTailorFieldsOnly();

        if (tailorsTable != null) {
            tailorsTable.getSelectionModel().clearSelection();
        }

        if (tailorNameField != null) {
            tailorNameField.requestFocus();
        }
    }

    private void clearTailorFieldsOnly() {

        if (tailorNameField != null) {
            tailorNameField.clear();
        }

        if (tailorPhoneField != null) {
            tailorPhoneField.clear();
        }
    }

    // DEACTIVATE TAILOR

    @FXML
    private void handleDeactivateTailor(ActionEvent event) {

        Model selectedTailor = tailorsTable.getSelectionModel()
                .getSelectedItem();

        if (selectedTailor == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Select Tailor",
                    "Please select a tailor to deactivate.");
            return;
        }

        if ("Inactive".equalsIgnoreCase(selectedTailor.getStatus())) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Already Inactive",
                    "This tailor is already inactive.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Deactivate Tailor");
        confirmation.setHeaderText(
                "Deactivate " + selectedTailor.getTailorName() + "?");

        confirmation.setContentText(
                "This tailor will no longer appear in the active "
                + "tailor selection list. Existing task history "
                + "will be preserved.");

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    service.deactivateTailor(selectedTailor.getTailorId());

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Tailor deactivated successfully.");

                    loadManagedTailors();
                    clearTailorFields();

                } catch (ClassNotFoundException | SQLException e) {
                    e.printStackTrace();

                    showAlert(Alert.AlertType.ERROR,
                            "Deactivate Error", e.getMessage());
                }
            }
        });
    }

    // ACTIVATE TAILOR

    @FXML
    private void handleActivateTailor(ActionEvent event) {

        Model selectedTailor = tailorsTable.getSelectionModel()
                .getSelectedItem();

        if (selectedTailor == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Select Tailor",
                    "Please select an inactive tailor to activate.");
            return;
        }

        if ("Active".equalsIgnoreCase(selectedTailor.getStatus())) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Already Active",
                    "This tailor is already active.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Activate Tailor");
        confirmation.setHeaderText(
                "Activate " + selectedTailor.getTailorName() + "?");

        confirmation.setContentText(
                "This tailor will become available in the active "
                + "tailor selection list.");

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    service.activateTailor(selectedTailor.getTailorId());

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Tailor activated successfully.");

                    loadManagedTailors();
                    clearTailorFields();

                } catch (ClassNotFoundException | SQLException e) {
                    e.printStackTrace();

                    showAlert(Alert.AlertType.ERROR,
                            "Activate Error", e.getMessage());
                }
            }
        });
    }

    // NAVIGATION

    private void navigate(
            ActionEvent event,
            String fxmlPath,
            String title
    ) throws IOException {

        URL resource = getClass().getResource(fxmlPath);

        if (resource == null) {
            throw new IOException(
                    "FXML resource not found: " + fxmlPath);
        }

        Parent root = FXMLLoader.load(resource);

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    // SIDEBAR NAVIGATION

    @FXML
    private void handleLogout(ActionEvent event) throws IOException {
        navigate(event, "/botique/FXMLDocument.fxml", "Logout");
    }

    @FXML
    private void handleDashboard(ActionEvent event) throws IOException {
        navigate(event, "/Dashboard/dash.fxml", "Dashboard");
    }

    @FXML
    private void handleCustomers(ActionEvent event) throws IOException {
        navigate(event, "/Customer/customer.fxml", "Customers");
    }

    @FXML
    private void handleMeasurements(ActionEvent event) throws IOException {
        navigate(event, "/Measurements/measurements.fxml", "Measurements");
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

    // OPEN ADD TAILORING POPUP

    @FXML
    private void handleAddTailoring(ActionEvent event) {
        openPopup(event,
                "/Tailoring/addTailoring.fxml",
                "Assign Tailoring Work");
    }

    // OPEN POPUP

    private void openPopup(
            ActionEvent event,
            String fxmlPath,
            String title
    ) {

        try {
            URL location = getClass().getResource(fxmlPath);

            if (location == null) {
                throw new IOException(
                        "FXML resource not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();

            Stage popup = new Stage();
            popup.setTitle(title);

            Stage owner = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            popup.initOwner(owner);
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.centerOnScreen();
            popup.showAndWait();

            if (tailoringTable != null) {
                loadTailoringTasks();
            }

        } catch (IOException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Popup Error", e.getMessage());
        }
    }

    // CANCEL POPUP

    @FXML
    private void handleCancel(ActionEvent event) {

        Stage popup = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        popup.close();
    }

    // SAVE TAILORING

    @FXML
    private void handleSaveTailoring(ActionEvent event) {

        if (!validateTailoringForm()) {
            return;
        }

        try {
            Model model = new Model();

            Customer.Model customer = selectedCustomer;
            Model selectedOrder = orderComboBox.getValue();
            Measurements.Model selectedMeasurement =
                    measurementComboBox.getValue();
            Model selectedTailor = tailorComboBox.getValue();

            model.setCustomerId(customer.getCustomerId());
            model.setCustomerName(customer.getCustomerName());

            model.setOrderId(selectedOrder.getOrderId());
            model.setMeasurementId(selectedMeasurement.getMeasurementId());

            model.setTailorId(selectedTailor.getTailorId());
            model.setTailorName(selectedTailor.getTailorName());

            model.setGarmentType(garmentTypeComboBox.getValue());
            model.setStartDate(startDatePicker.getValue());
            model.setDeliveryDate(deliveryDatePicker.getValue());
            model.setWorkStatus(workStatusComboBox.getValue());
            model.setWorkNotes(workNotesArea.getText().trim());

            service.saveTailoringTask(model);

            showAlert(Alert.AlertType.INFORMATION,
                    "Success",
                    "Tailoring task saved successfully.");

            Stage popup = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            popup.close();

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to save tailoring task.\n" + e.getMessage());
        }
    }

    // UPDATE TAILORING

    @FXML
    private void handleUpdateTailoring(ActionEvent event) {

        if (!validateTailoringForm()) {
            return;
        }

        try {
            Model model = new Model();

            model.setTaskId(
                    Integer.parseInt(taskIdField.getText().trim()));

            Customer.Model customer = selectedCustomer;
            Model selectedOrder = orderComboBox.getValue();
            Measurements.Model selectedMeasurement =
                    measurementComboBox.getValue();
            Model selectedTailor = tailorComboBox.getValue();

            model.setCustomerId(customer.getCustomerId());
            model.setCustomerName(customer.getCustomerName());

            model.setOrderId(selectedOrder.getOrderId());
            model.setMeasurementId(selectedMeasurement.getMeasurementId());

            model.setTailorId(selectedTailor.getTailorId());
            model.setTailorName(selectedTailor.getTailorName());

            model.setGarmentType(garmentTypeComboBox.getValue());
            model.setStartDate(startDatePicker.getValue());
            model.setDeliveryDate(deliveryDatePicker.getValue());
            model.setWorkStatus(workStatusComboBox.getValue());
            model.setWorkNotes(workNotesArea.getText().trim());

            service.updateTailoringTask(model);

            showAlert(Alert.AlertType.INFORMATION,
                    "Success",
                    "Tailoring task updated successfully.");

            Stage popup = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            popup.close();

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Task ID",
                    "Please check the Task ID.");

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error", e.getMessage());
        }
    }

    // VALIDATE TAILORING FORM

    private boolean validateTailoringForm() {

        if (customerSearchField == null
                || customerResultsList == null
                || orderComboBox == null
                || measurementComboBox == null
                || garmentTypeComboBox == null
                || tailorComboBox == null
                || workStatusComboBox == null
                || startDatePicker == null
                || deliveryDatePicker == null) {

            showAlert(Alert.AlertType.ERROR,
                    "Form Error",
                    "Please check the FXML field connections.");

            return false;
        }

        if (selectedCustomer == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please search and select a customer.");
            return false;
        }

        if (orderComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a tailoring order.");
            return false;
        }

        if (measurementComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a customer measurement.");
            return false;
        }

        if (garmentTypeComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a garment type.");
            return false;
        }

        if (tailorComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select an assigned tailor.");
            return false;
        }

        if (startDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a start date.");
            return false;
        }

        if (deliveryDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a delivery date.");
            return false;
        }

        if (workStatusComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Required Field",
                    "Please select a work status.");
            return false;
        }

        LocalDate startDate = startDatePicker.getValue();
        LocalDate deliveryDate = deliveryDatePicker.getValue();

        if (deliveryDate.isBefore(startDate)) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Date",
                    "Delivery date cannot be before the start date.");
            return false;
        }

        return true;
    }

    // CLOSE POPUP

    @FXML
    private void handleClose(ActionEvent event) {

        Stage popup = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        popup.close();
    }

    // COMMON ALERT

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
