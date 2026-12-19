
package Customer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.beans.property.ReadOnlyObjectWrapper;

public class CustomerController {

    private static final Logger LOGGER =
            Logger.getLogger(CustomerController.class.getName());

    // CUSTOMER TABLE COLUMNS

    @FXML
    private TableColumn<Model, Integer> customerIdColumn;

    @FXML
    private TableColumn<Model, String> customerNameColumn;

    @FXML
    private TableColumn<Model, String> phoneColumn;

    @FXML
    private TableColumn<Model, String> emailColumn;

    @FXML
    private TableColumn<Model, String> addressColumn;

    @FXML
    private TableColumn<Model, Model> actionsColumn;

    @FXML
    private TableView<Model> customerTable;


    // CUSTOMER FORM FIELDS

    @FXML
    private TextField customerNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextArea addressArea;

    @FXML
    private TextField customerSearchField;


    // VIEW CUSTOMER FIELDS

    @FXML
    private Label viewCustomerIdLabel;

    @FXML
    private Label viewCustomerNameLabel;

    @FXML
    private Label viewPhoneLabel;

    @FXML
    private Label viewEmailLabel;

    @FXML
    private TextArea viewAddressArea;


    // OBJECTS

    private final ObservableList<Model> customerList =
            FXCollections.observableArrayList();

    private Model selectedCustomer;

    private final Service service = new Service();


    // INITIALIZE

    @FXML
    private void initialize() {

        if (customerTable == null) {
            return;
        }

        customerIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerId"));

        customerNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName"));

        phoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        emailColumn.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        addressColumn.setCellValueFactory(
                new PropertyValueFactory<>("address"));

        actionsColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(data.getValue()));

        setupActionsColumn();

        try {
            loadCustomers();
        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to load customers", e);
            showAlert("Database Error",
                    "Unable to load customer records.");
        }
    }


    // LOAD CUSTOMERS

    private void loadCustomers()
            throws ClassNotFoundException, SQLException {

        customerList.setAll(service.view());
        customerTable.setItems(customerList);
    }


    // ACTIONS COLUMN

    private void setupActionsColumn() {

        actionsColumn.setPrefWidth(200);
        actionsColumn.setMinWidth(200);
        actionsColumn.setMaxWidth(200);

        actionsColumn.setCellFactory(column ->
                new TableCell<Model, Model>() {

            private final Button viewButton = new Button("View");
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");

            {
                viewButton.setPrefWidth(55);
                editButton.setPrefWidth(55);
                deleteButton.setPrefWidth(65);

                viewButton.setStyle(
                        "-fx-background-color: #C6A15B;"
                        + "-fx-text-fill: #123D32;");

                editButton.setStyle(
                        "-fx-background-color: #1C493D;"
                        + "-fx-text-fill: white;");

                deleteButton.setStyle(
                        "-fx-background-color: #8B3A3A;"
                        + "-fx-text-fill: white;");

                viewButton.setOnAction(event -> {
                    Model customer = getTableView()
                            .getItems().get(getIndex());

                    try {
                        openViewCustomer(customer);
                    } catch (IOException e) {
                        LOGGER.log(Level.SEVERE,
                                "Unable to open customer view", e);
                        showAlert("Error",
                                "Unable to open customer details.");
                    }
                });

                editButton.setOnAction(event -> {
                    Model customer = getTableView()
                            .getItems().get(getIndex());

                    openEditCustomer(customer);
                });

                deleteButton.setOnAction(event -> {
                    Model customer = getTableView()
                            .getItems().get(getIndex());

                    try {
                        deleteCustomer(customer);
                    } catch (ClassNotFoundException | SQLException e) {
                        LOGGER.log(Level.SEVERE,
                                "Unable to delete customer", e);
                        showAlert("Database Error",
                                "Unable to delete customer. "
                                + "Related records may exist.");
                    }
                });
            }

            @Override
            protected void updateItem(Model item, boolean empty) {

                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5);
                    buttons.setAlignment(Pos.CENTER);
                    buttons.getChildren().addAll(
                            viewButton, editButton, deleteButton);
                    setGraphic(buttons);
                }
            }
        });
    }


    // OPEN EDIT CUSTOMER POPUP

    private void openEditCustomer(Model customer) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("editCustomer.fxml"));

            Parent root = loader.load();

            CustomerController controller = loader.getController();
            controller.setSelectedCustomer(customer);

            Stage popup = new Stage();
            popup.setTitle("Edit Customer");
            popup.setScene(new Scene(root));
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setResizable(false);
            popup.showAndWait();

            loadCustomers();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to open edit customer window", e);
            showAlert("Error",
                    "Unable to open Edit Customer window.");

        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to refresh customers", e);
            showAlert("Database Error",
                    "Unable to refresh customer records.");
        }
    }


    // SET SELECTED CUSTOMER

    private void setSelectedCustomer(Model customer) {

        selectedCustomer = customer;

        customerNameField.setText(customer.getCustomerName());
        phoneField.setText(customer.getPhone());
        emailField.setText(customer.getEmail() == null
                ? "" : customer.getEmail());
        addressArea.setText(customer.getAddress() == null
                ? "" : customer.getAddress());
    }


    // LOGOUT

    @FXML
    private void handleLogout(ActionEvent event)
            throws IOException {

        navigate(event, "/botique/FXMLDocument.fxml", "Login");
    }


    // DASHBOARD

    @FXML
    private void handleDashboard(ActionEvent event)
            throws IOException {

        navigate(event, "/Dashboard/dash.fxml", "Dashboard");
    }


    // MEASUREMENTS

    @FXML
    private void handleMeaurements(ActionEvent event)
            throws IOException {

        navigate(event,
                "/Measurements/measurements.fxml", "Measurements");
    }


    // TAILORING

    @FXML
    private void handleTailoring(ActionEvent event)
            throws IOException {

        navigate(event, "/Tailoring/tailoring.fxml", "Tailoring");
    }


    // INVENTORY

    @FXML
    private void handleInventory(ActionEvent event)
            throws IOException {

        navigate(event, "/Inventory/Inventory.fxml", "Inventory");
    }


    // ORDERS

    @FXML
    private void handleOrders(ActionEvent event)
            throws IOException {

        navigate(event, "/Orders/orders.fxml", "Orders");
    }


    // BILLING

    @FXML
    private void handleBilling(ActionEvent event)
            throws IOException {

        navigate(event, "/Billing/billing.fxml", "Billing");
    }


    // REPORTS

    @FXML
    private void handleReports(ActionEvent event)
            throws IOException {

        navigate(event, "/Reports/reports.fxml", "Reports");
    }


    // SETTINGS

    @FXML
    private void handleSettings(ActionEvent event)
            throws IOException {

        navigate(event, "/Settings/settings.fxml", "Settings");
    }


    // COMMON NAVIGATION

    private void navigate(ActionEvent event,
                          String fxmlPath,
                          String title) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource(fxmlPath));

        Stage stage = (Stage) ((Node)
                event.getSource()).getScene().getWindow();

        stage.setTitle(title);
        stage.setMaximized(true);
        stage.setScene(new Scene(root));
        stage.show();
    }


    // OPEN ADD CUSTOMER POPUP

    @FXML
    private void handleAddCustomer(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("addCustomer.fxml"));

            Parent root = loader.load();

            Stage popup = new Stage();
            popup.setTitle("Add New Customer");
            popup.setScene(new Scene(root));
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setResizable(false);
            popup.showAndWait();

            loadCustomers();

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to open add customer window", e);
            showAlert("Error",
                    "Unable to open Add Customer window.");

        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to refresh customers", e);
            showAlert("Database Error",
                    "Unable to refresh customer records.");
        }
    }


    // CANCEL BUTTON

    @FXML
    private void handleCancel(ActionEvent event) {

        Stage popup = (Stage) ((Node)
                event.getSource()).getScene().getWindow();

        popup.close();
    }


    // SAVE CUSTOMER

    @FXML
    private void handleSaveCustomer(ActionEvent event) {

        try {
            Model m = new Model();

            m.setCustomerName(customerNameField.getText());
            m.setPhone(phoneField.getText());
            m.setEmail(emailField.getText());
            m.setAddress(addressArea.getText());

            int result = service.insert(m);

            if (result > 0) {
                showAlert("Success",
                        "Customer saved successfully.");

                closePopup(event);
            } else {
                showAlert("Error",
                        "Customer could not be saved.");
            }

        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());

        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to save customer", e);
            showAlert("Database Error",
                    "Unable to save customer details.");
        }
    }


    // UPDATE CUSTOMER

    @FXML
    private void handleUpdateCustomer(ActionEvent event) {

        if (selectedCustomer == null) {
            showAlert("Error", "No customer selected.");
            return;
        }

        try {
            selectedCustomer.setCustomerName(
                    customerNameField.getText());

            selectedCustomer.setPhone(
                    phoneField.getText());

            selectedCustomer.setEmail(
                    emailField.getText());

            selectedCustomer.setAddress(
                    addressArea.getText());

            int result = service.update(selectedCustomer);

            if (result > 0) {
                showAlert("Success",
                        "Customer details updated successfully.");

                closePopup(event);
            } else {
                showAlert("Error",
                        "Customer details could not be updated.");
            }

        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());

        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to update customer", e);
            showAlert("Database Error",
                    "Unable to update customer details.");
        }
    }


    // CLOSE POPUP

    private void closePopup(ActionEvent event) {

        Stage popup = (Stage) ((Node)
                event.getSource()).getScene().getWindow();

        popup.close();
    }


    // ALERT METHOD

    private void showAlert(String title, String message) {

        Alert.AlertType type =
                title.equals("Success")
                ? Alert.AlertType.INFORMATION
                : Alert.AlertType.WARNING;

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    // SEARCH CUSTOMER

    @FXML
    private void handleSearchCustomer(ActionEvent event) {

        try {
            String keyword = customerSearchField.getText();

            customerList.setAll(service.search(keyword));
            customerTable.setItems(customerList);

        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to search customers", e);
            showAlert("Database Error",
                    "Unable to search customer records.");
        }
    }


    // CLEAR SEARCH

    @FXML
    private void handleClearSearch(ActionEvent event) {

        customerSearchField.clear();

        try {
            loadCustomers();
        } catch (ClassNotFoundException | SQLException e) {
            LOGGER.log(Level.SEVERE,
                    "Unable to reload customers", e);
            showAlert("Database Error",
                    "Unable to reload customer records.");
        }
    }


    // OPEN VIEW CUSTOMER POPUP

    private void openViewCustomer(Model customer)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("viewCustomer.fxml"));

        Parent root = loader.load();

        CustomerController controller = loader.getController();
        controller.setViewCustomer(customer);

        Stage stage = new Stage();
        stage.setTitle("View Customer Details");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.showAndWait();
    }


    // SET VIEW CUSTOMER DETAILS

    public void setViewCustomer(Model customer) {

        viewCustomerIdLabel.setText(
                String.valueOf(customer.getCustomerId()));

        viewCustomerNameLabel.setText(
                customer.getCustomerName());

        viewPhoneLabel.setText(customer.getPhone());

        viewEmailLabel.setText(
                customer.getEmail() == null
                || customer.getEmail().isBlank()
                ? "--" : customer.getEmail());

        viewAddressArea.setText(
                customer.getAddress() == null
                || customer.getAddress().isBlank()
                ? "--" : customer.getAddress());
    }


    // DELETE CUSTOMER

    private void deleteCustomer(Model customer)
            throws ClassNotFoundException, SQLException {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Customer");
        alert.setHeaderText("Confirm Customer Deletion");
        alert.setContentText(
                "Are you sure you want to delete "
                + customer.getCustomerName() + "?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            int status = service.delete(customer.getCustomerId());

            if (status > 0) {
                loadCustomers();

                showAlert("Success",
                        "Customer deleted successfully!");
            } else {
                showAlert("Error",
                        "Customer could not be deleted.");
            }
        }
    }
}
