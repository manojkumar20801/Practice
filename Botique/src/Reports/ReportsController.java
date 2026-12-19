
package Reports;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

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

import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ReportsController implements Initializable {

    private final Service service = new Service();

    private final ObservableList<Model> reportList =
            FXCollections.observableArrayList();

    // SUMMARY CARDS
    @FXML private Label totalSalesValue;
    @FXML private Label completedOrdersValue;
    @FXML private Label paymentsReceivedValue;
    @FXML private Label outstandingBalanceValue;

    // CHARTS
    @FXML private BarChart<String, Number> monthlySalesChart;
    @FXML private PieChart orderStatusChart;

    // DATE FILTERS
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;

    // REPORT FILTERS
    @FXML private ComboBox<String> reportTypeComboBox;
    @FXML private TextField reportSearchField;
    @FXML private TableView<Model> reportsTable;

    // TABLE COLUMNS
    @FXML private TableColumn<Model, String> reportTypeColumn;
    @FXML private TableColumn<Model, LocalDate> reportDateColumn;
    @FXML private TableColumn<Model, Integer> totalOrdersColumn;
    @FXML private TableColumn<Model, BigDecimal> totalSalesColumn;
    @FXML private TableColumn<Model, BigDecimal> amountReceivedColumn;
    @FXML private TableColumn<Model, BigDecimal> balanceColumn;

    // INITIALIZE
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setupTableColumns();

        reportTypeComboBox.setItems(
            FXCollections.observableArrayList(
                "All Reports",
                "Daily Summary"
            )
        );

        reportTypeComboBox.setValue("All Reports");

        reportTypeComboBox.setOnAction(event -> applyFilters());

        loadSummaryCards();
        loadCharts();
    }

    // SETUP TABLE COLUMNS
    private void setupTableColumns() {

        reportTypeColumn.setCellValueFactory(
            new PropertyValueFactory<>("reportType")
        );

        reportDateColumn.setCellValueFactory(
            new PropertyValueFactory<>("reportDate")
        );

        totalOrdersColumn.setCellValueFactory(
            new PropertyValueFactory<>("totalOrders")
        );

        totalSalesColumn.setCellValueFactory(
            new PropertyValueFactory<>("totalSales")
        );

        amountReceivedColumn.setCellValueFactory(
            new PropertyValueFactory<>("amountReceived")
        );

        balanceColumn.setCellValueFactory(
            new PropertyValueFactory<>("balance")
        );
    }

    // LOAD SUMMARY CARDS
    private void loadSummaryCards() {

        try {

            totalSalesValue.setText(
                formatAmount(service.getTotalSales())
            );

            completedOrdersValue.setText(
                String.valueOf(service.getCompletedOrders())
            );

            paymentsReceivedValue.setText(
                formatAmount(service.getPaymentsReceived())
            );

            outstandingBalanceValue.setText(
                formatAmount(service.getOutstandingBalance())
            );

        } catch (SQLException | ClassNotFoundException e) {

            e.printStackTrace();

            showError("Reports",
                    "Unable to load summary details.");
        }
    }

    // FORMAT AMOUNT
    private String formatAmount(BigDecimal amount) {

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        return "₹ " + amount.toPlainString();
    }

    // LOAD CHARTS
    private void loadCharts() {

        loadMonthlySalesChart();
        loadOrderStatusChart();
    }

    // MONTHLY SALES BAR CHART
    private void loadMonthlySalesChart() {

        try {

            Map<String, BigDecimal> monthlySales =
                    service.getMonthlySales();

            XYChart.Series<String, Number> series =
                    new XYChart.Series<>();

            series.setName("Monthly Sales");

            for (Map.Entry<String, BigDecimal> entry
                    : monthlySales.entrySet()) {

                BigDecimal sales = entry.getValue();

                series.getData().add(
                    new XYChart.Data<>(
                        entry.getKey(),
                        sales == null ? 0 : sales.doubleValue()
                    )
                );
            }

            monthlySalesChart.getData().clear();

            if (!series.getData().isEmpty()) {
                monthlySalesChart.getData().add(series);
            }

        } catch (SQLException | ClassNotFoundException e) {

            e.printStackTrace();

            showError("Monthly Sales Chart",
                    "Unable to load monthly sales data.");
        }
    }

    // ORDER STATUS PIE CHART
    private void loadOrderStatusChart() {

        try {

            Map<String, Integer> statusData =
                    service.getOrderStatusSummary();

            orderStatusChart.getData().clear();

            for (Map.Entry<String, Integer> entry
                    : statusData.entrySet()) {

                orderStatusChart.getData().add(
                    new PieChart.Data(
                        entry.getKey(),
                        entry.getValue()
                    )
                );
            }

        } catch (SQLException | ClassNotFoundException e) {

            e.printStackTrace();

            showError("Order Status Chart",
                    "Unable to load order status data.");
        }
    }

    // FILTER REPORTS
    @FXML
    private void handleFilterReport(ActionEvent event) {

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate == null || toDate == null) {

            showWarning("Date Filter",
                    "Please select both From Date and To Date.");
            return;
        }

        if (fromDate.isAfter(toDate)) {

            showWarning("Date Filter",
                    "From Date cannot be after To Date.");
            return;
        }

        try {

            List<Model> reports =
                    service.getDateRangeReports(fromDate, toDate);

            reportList.setAll(reports);

            applyFilters();

        } catch (SQLException | ClassNotFoundException e) {

            e.printStackTrace();

            showError("Reports",
                    "Unable to filter reports.");
        }
    }

    // SEARCH REPORTS
    @FXML
    private void handleSearchReports(ActionEvent event) {
        applyFilters();
    }

    // APPLY ALL FILTERS
    private void applyFilters() {

        String selectedType = reportTypeComboBox.getValue();
        String searchText = reportSearchField.getText();

        ObservableList<Model> filteredList =
                FXCollections.observableArrayList();

        for (Model model : reportList) {

            boolean typeMatches =
                    selectedType == null
                    || selectedType.equals("All Reports")
                    || selectedType.equals(model.getReportType());

            String date = String.valueOf(model.getReportDate());
            String type = String.valueOf(model.getReportType());

            boolean searchMatches =
                    searchText == null
                    || searchText.trim().isEmpty()
                    || date.toLowerCase().contains(
                            searchText.trim().toLowerCase())
                    || type.toLowerCase().contains(
                            searchText.trim().toLowerCase());

            if (typeMatches && searchMatches) {
                filteredList.add(model);
            }
        }

        reportsTable.setItems(filteredList);
    }

    // EXPORT REPORTS
    @FXML
    private void handleExportReport(ActionEvent event) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Export Reports");
        fileChooser.setInitialFileName("Reports.csv");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "CSV Files", "*.csv"
            )
        );

        Stage stage = (Stage)
                reportsTable.getScene().getWindow();

        File file = fileChooser.showSaveDialog(stage);

        if (file == null) {
            return;
        }

        try (PrintWriter writer = new PrintWriter(
                file, StandardCharsets.UTF_8)) {

            writer.println(
                "Report Type,Report Date,Total Orders,"
                + "Total Sales,Amount Received,Balance"
            );

            for (Model model : reportsTable.getItems()) {

                writer.println(
                    csv(model.getReportType()) + ","
                    + csv(String.valueOf(model.getReportDate())) + ","
                    + model.getTotalOrders() + ","
                    + csv(model.getTotalSales() == null
                            ? "" : model.getTotalSales().toPlainString()) + ","
                    + csv(model.getAmountReceived() == null
                            ? "" : model.getAmountReceived().toPlainString()) + ","
                    + csv(model.getBalance() == null
                            ? "" : model.getBalance().toPlainString())
                );
            }

            showInformation("Export Successful",
                    "Reports exported successfully.");

        } catch (IOException e) {

            e.printStackTrace();

            showError("Export Error",
                    "Unable to export reports.");
        }
    }

    // CSV FORMAT
    private String csv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ALERTS
    private void showWarning(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // COMMON NAVIGATION
    private void navigateTo(String fxmlPath, ActionEvent event) {

        try {

            URL resource = getClass().getResource(fxmlPath);

            if (resource == null) {
                throw new IOException(
                    "FXML file not found: " + fxmlPath
                );
            }

            Parent root = FXMLLoader.load(resource);

            Stage stage = (Stage)
                    ((Node) event.getSource())
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showError("Navigation Error",
                    "Unable to open the selected screen.");
        }
    }

    // SIDEBAR NAVIGATION
    @FXML
    private void handleDashboard(ActionEvent event) {
        navigateTo("/Dashboard/dash.fxml", event);
    }

    @FXML
    private void handleCustomers(ActionEvent event) {
        navigateTo("/Customer/customer.fxml", event);
    }

    @FXML
    private void handleMeasurements(ActionEvent event) {
        navigateTo("/Measurements/measurements.fxml", event);
    }

    @FXML
    private void handleTailoring(ActionEvent event) {
        navigateTo("/Tailoring/tailoring.fxml", event);
    }

    @FXML
    private void handleInventory(ActionEvent event) {
        navigateTo("/Inventory/Inventory.fxml", event);
    }

    @FXML
    private void handleOrders(ActionEvent event) {
        navigateTo("/Orders/orders.fxml", event);
    }

    @FXML
    private void handleBilling(ActionEvent event) {
        navigateTo("/Billing/billing.fxml", event);
    }

    @FXML
    private void handleSettings(ActionEvent event) {
        navigateTo("/Settings/settings.fxml", event);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        navigateTo("/botique/FXMLDocument.fxml", event);
    }
}
