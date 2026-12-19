
package Settings;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.Modality;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class SettingsController implements Initializable {

    // TEXT FIELDS
    @FXML private TextField boutiqueNameField;
    @FXML private TextField contactField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private TextField gstNumberField;
    @FXML private TextField deliveryDaysField;
    @FXML private TextField lowStockLevelField;

    // COMBO BOXES
    @FXML private ComboBox<String> businessTypeCombo;
    @FXML private ComboBox<String> orderStatusCombo;
    @FXML private ComboBox<String> paymentMethodCombo;
    @FXML private ComboBox<String> themeCombo;

    private final Service service = new Service();

    // INITIALIZE
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        businessTypeCombo.getItems().addAll(
            "Boutique",
            "Tailoring",
            "Boutique & Tailoring"
        );

        orderStatusCombo.getItems().addAll(
            "Pending",
            "In Progress",
            "Completed",
            "Cancelled"
        );

        paymentMethodCombo.getItems().addAll(
            "Cash",
            "UPI",
            "Card",
            "Bank Transfer"
        );

        themeCombo.getItems().addAll(
            "Emerald Green",
            "Classic Cream",
            "Royal Gold"
        );

        loadSettings();
    }

    // LOAD SETTINGS
    private void loadSettings() {

        try {
            Model model = service.getSettings();

            if (model != null) {

                boutiqueNameField.setText(model.getBoutiqueName());
                contactField.setText(model.getContactNumber());
                emailField.setText(model.getEmailAddress());
                addressField.setText(model.getAddress());
                gstNumberField.setText(model.getGstNumber());

                businessTypeCombo.setValue(model.getBusinessType());

                deliveryDaysField.setText(
                    String.valueOf(model.getDeliveryDays())
                );

                orderStatusCombo.setValue(model.getOrderStatus());
                paymentMethodCombo.setValue(model.getPaymentMethod());

                lowStockLevelField.setText(
                    String.valueOf(model.getLowStockLevel())
                );

                themeCombo.setValue(model.getTheme());
            }

        } catch (SQLException | ClassNotFoundException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                "Unable to load settings: " + e.getMessage()
            );
        }
    }

    // SAVE SETTINGS
    @FXML
    private void handleSaveSettings(ActionEvent event) {

        try {
            Model model = new Model();

            model.setBoutiqueName(
                boutiqueNameField.getText().trim()
            );

            model.setContactNumber(
                contactField.getText().trim()
            );

            model.setEmailAddress(
                emailField.getText().trim()
            );

            model.setAddress(
                addressField.getText().trim()
            );

            model.setGstNumber(
                gstNumberField.getText().trim()
            );

            model.setBusinessType(
                businessTypeCombo.getValue()
            );

            model.setDeliveryDays(
                parseNumber(
                    deliveryDaysField.getText(),
                    "Delivery days"
                )
            );

            model.setOrderStatus(
                orderStatusCombo.getValue()
            );

            model.setPaymentMethod(
                paymentMethodCombo.getValue()
            );

            model.setLowStockLevel(
                parseNumber(
                    lowStockLevelField.getText(),
                    "Low stock level"
                )
            );

            model.setTheme(
                themeCombo.getValue()
            );

            service.saveSettings(model);

            showAlert(
                Alert.AlertType.INFORMATION,
                "Success",
                "Settings saved successfully."
            );

        } catch (IllegalArgumentException e) {

            showAlert(
                Alert.AlertType.WARNING,
                "Invalid Input",
                e.getMessage()
            );

        } catch (SQLException | ClassNotFoundException e) {

            showAlert(
                Alert.AlertType.ERROR,
                "Database Error",
                "Unable to save settings: " + e.getMessage()
            );
        }
    }

    // RESET SETTINGS
    @FXML
    private void handleResetSettings(ActionEvent event) {

        Alert confirm = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirm.setTitle("Reset Settings");
        confirm.setHeaderText("Are you sure?");
        confirm.setContentText(
            "This will delete the saved boutique settings."
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {
                    service.resetSettings();

                    clearFields();

                    showAlert(
                        Alert.AlertType.INFORMATION,
                        "Reset Successful",
                        "Settings have been reset."
                    );

                } catch (SQLException | ClassNotFoundException e) {

                    showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to reset settings: " + e.getMessage()
                    );
                }
            }
        });
    }

    // CLEAR FORM
    private void clearFields() {

        boutiqueNameField.clear();
        contactField.clear();
        emailField.clear();
        addressField.clear();
        gstNumberField.clear();
        deliveryDaysField.clear();
        lowStockLevelField.clear();

        businessTypeCombo.setValue(null);
        orderStatusCombo.setValue(null);
        paymentMethodCombo.setValue(null);
        themeCombo.setValue(null);
    }

    // NUMBER VALIDATION
    private int parseNumber(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        try {
            int number = Integer.parseInt(value.trim());

            if (number < 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "Enter a valid non-negative number for "
                + fieldName + "."
            );
        }
    }

    // ALERT
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // MANAGE TAILORS POPUP
    @FXML
    private void handleManageTailors(ActionEvent event) {

        try {

            URL fxmlLocation = getClass().getResource(
                    "/Settings/manageTailors.fxml"
            );

            if (fxmlLocation == null) {
                throw new IOException(
                    "manageTailors.fxml not found. "
                    + "Check the FXML file path."
                );
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Manage Tailors");
            stage.setScene(new Scene(root));

            stage.initModality(Modality.APPLICATION_MODAL);

            Stage owner = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.initOwner(owner);

            stage.setResizable(false);

            stage.showAndWait();

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                Alert.AlertType.ERROR,
                "Popup Error",
                "Unable to open Manage Tailors:\n"
                + e.getMessage()
            );
        }
    }

    // NAVIGATION HELPER
    private void navigate(ActionEvent event, String path)
            throws IOException {

        Parent root = FXMLLoader.load(
            getClass().getResource(path)
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    // DASHBOARD
    @FXML
    private void handleDashboard(ActionEvent event)
            throws IOException {

        navigate(event, "/Dashboard/dash.fxml");
    }

    // CUSTOMERS
    @FXML
    private void handleCustomers(ActionEvent event)
            throws IOException {

        navigate(event, "/Customer/customer.fxml");
    }

    // MEASUREMENTS
    @FXML
    private void handleMeasurements(ActionEvent event)
            throws IOException {

        navigate(event, "/Measurements/measurements.fxml");
    }

    // TAILORING
    @FXML
    private void handleTailoring(ActionEvent event)
            throws IOException {

        navigate(event, "/Tailoring/tailoring.fxml");
    }

    // INVENTORY
    @FXML
    private void handleInventory(ActionEvent event)
            throws IOException {

        navigate(event, "/Inventory/Inventory.fxml");
    }

    // ORDERS
    @FXML
    private void handleOrders(ActionEvent event)
            throws IOException {

        navigate(event, "/Orders/orders.fxml");
    }

    // BILLING
    @FXML
    private void handleBilling(ActionEvent event)
            throws IOException {

        navigate(event, "/Billing/billing.fxml");
    }

    // REPORTS
    @FXML
    private void handleReports(ActionEvent event)
            throws IOException {

        navigate(event, "/Reports/reports.fxml");
    }

    // LOGOUT
    @FXML
    private void handleLogout(ActionEvent event)
            throws IOException {

        navigate(event, "/botique/FXMLDocument.fxml");
    }
}
