
package dashboard;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class DashController implements Initializable {

    @FXML
    private Button logoutButton;

    @FXML
    private Label headerDateLabel;

    @FXML
    private Label totalCustomersLabel;

    @FXML
    private Label totalOrdersLabel;

    @FXML
    private Label pendingOrdersLabel;

    @FXML
    private Label monthlySalesLabel;

    @FXML
    private BarChart<String, Number> monthlySalesChart;

    @FXML
    private PieChart orderStatusChart;

    @FXML
    private TableView<Model> recentOrdersTable;

    @FXML
    private TableColumn<Model, Integer> orderIdColumn;

    @FXML
    private TableColumn<Model, String> customerColumn;

    @FXML
    private TableColumn<Model, String> dressTypeColumn;

    @FXML
    private TableColumn<Model, String> statusColumn;

    @FXML
    private TableColumn<Model, LocalDate> dateColumn;

    @FXML
    private Label lowStockCountLabel;

    private final Service service = new Service();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setCurrentDate();

        configureRecentOrdersTable();

        loadDashboardSummary();

        loadRecentOrders();

        loadMonthlySalesChart();

        loadOrderStatusChart();
    }

    // Current Date
    private void setCurrentDate() {

        if (headerDateLabel != null) {

            String date = LocalDate.now().format(
                    DateTimeFormatter.ofPattern("dd MMMM yyyy")
            );

            headerDateLabel.setText(date);
        }
    }

    // Configure Recent Orders Table
    private void configureRecentOrdersTable() {

        if (recentOrdersTable == null) {
            return;
        }

        orderIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderId")
        );

        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        dressTypeColumn.setCellValueFactory(
                new PropertyValueFactory<>("dressType")
        );

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderDate")
        );
    }

    // Load Dashboard Summary
    private void loadDashboardSummary() {

        Model model = service.getDashboardSummary();

        if (model == null) {
            return;
        }

        totalCustomersLabel.setText(
                String.valueOf(model.getTotalCustomers())
        );

        totalOrdersLabel.setText(
                String.valueOf(model.getTotalOrders())
        );

        pendingOrdersLabel.setText(
                String.valueOf(model.getPendingOrders())
        );

        NumberFormat currencyFormat =
                NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        monthlySalesLabel.setText(
                currencyFormat.format(model.getMonthlySales())
        );

        lowStockCountLabel.setText(
                String.valueOf(model.getLowStockCount())
        );
    }

    // Load Recent Orders
    private void loadRecentOrders() {

        List<Model> orders = service.getRecentOrders();

        if (recentOrdersTable != null) {

            recentOrdersTable.setItems(
                    FXCollections.observableArrayList(orders)
            );
        }
    }

    // Load Monthly Sales Bar Chart
    private void loadMonthlySalesChart() {

        if (monthlySalesChart == null) {
            return;
        }

        monthlySalesChart.getData().clear();

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Payment Received");

        List<Model> monthlySales = service.getMonthlySales();

        for (Model model : monthlySales) {

            series.getData().add(
                    new XYChart.Data<>(
                            model.getDressType(),
                            model.getMonthlySales()
                    )
            );
        }

        monthlySalesChart.getData().add(series);
    }

    // Load Order Status Pie Chart
    private void loadOrderStatusChart() {

        if (orderStatusChart == null) {
            return;
        }

        orderStatusChart.getData().clear();

        List<Model> orderStatus = service.getOrderStatus();

        for (Model model : orderStatus) {

            PieChart.Data data = new PieChart.Data(
                    model.getStatus(),
                    model.getTotalOrders()
            );

            orderStatusChart.getData().add(data);
        }
    }

    // Common Navigation Method
    private void navigateTo(ActionEvent event, String fxmlPath,
                            String title) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource(fxmlPath)
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    // Logout
    @FXML
    private void handleLogout(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/botique/FXMLDocument.fxml",
                "Login"
        );
    }

    // Customers
    @FXML
    private void handleCustomers(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Customer/customer.fxml",
                "Customer Management"
        );
    }

    // Measurements
    @FXML
    private void handleMeaurements(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Measurements/measurements.fxml",
                "Measurements"
        );
    }

    // Tailoring
    @FXML
    private void handleTailoring(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Tailoring/tailoring.fxml",
                "Tailoring"
        );
    }

    // Inventory
    @FXML
    private void handleInventory(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Inventory/Inventory.fxml",
                "Inventory"
        );
    }

    // Orders
    @FXML
    private void handleOrders(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Orders/orders.fxml",
                "Orders"
        );
    }

    // Billing
    @FXML
    private void handleBilling(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Billing/billing.fxml",
                "Billing"
        );
    }

    // Reports
    @FXML
    private void handleReports(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Reports/reports.fxml",
                "Reports"
        );
    }

    // Settings
    @FXML
    private void handleSettings(ActionEvent event) throws IOException {

        navigateTo(
                event,
                "/Settings/settings.fxml",
                "Settings"
        );
    }
    @FXML
private void handleNewCustomer(ActionEvent event) throws IOException {
    navigateTo(event, "/Customer/customer.fxml", "Customer Management");
}

@FXML
private void handleNewOrder(ActionEvent event) throws IOException {
    navigateTo(event, "/Orders/orders.fxml", "Orders");
}

@FXML
private void handleCreateBill(ActionEvent event) throws IOException {
    navigateTo(event, "/Billing/billing.fxml", "Billing");
}

@FXML
private void handleAddStock(ActionEvent event) throws IOException {
    navigateTo(event, "/Inventory/Inventory.fxml", "Inventory");
}
}
