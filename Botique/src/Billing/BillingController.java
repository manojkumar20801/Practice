
package Billing;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class BillingController {

    private final Service service = new Service();

    private Model selectedInvoice;

    // ==========================================
    // BILLING TABLE
    // ==========================================

    @FXML private TableView<Model> billingTable;

    @FXML private TableColumn<Model, Integer> billIdColumn;
    @FXML private TableColumn<Model, String> billCustomerColumn;
    @FXML private TableColumn<Model, Integer> billOrderColumn;
    @FXML private TableColumn<Model, LocalDate> billDateColumn;
    @FXML private TableColumn<Model, BigDecimal> billAmountColumn;
    @FXML private TableColumn<Model, BigDecimal> billPaidColumn;
    @FXML private TableColumn<Model, BigDecimal> billBalanceColumn;
    @FXML private TableColumn<Model, String> billStatusColumn;
    @FXML private TableColumn<Model, Void> billActionsColumn;

    // ==========================================
    // SUMMARY
    // ==========================================

    @FXML private Label totalInvoicesLabel;
    @FXML private Label summaryTotalAmountLabel;
    @FXML private Label amountReceivedLabel;
    @FXML private Label outstandingBalanceLabel;

    @FXML private TextField billSearchField;

    // ==========================================
    // CREATE INVOICE
    // ==========================================

    @FXML private TextField invoiceIdField;
    @FXML private ComboBox<Dao.OrderOption> orderComboBox;
    @FXML private TextField customerNameField;
    @FXML private DatePicker invoiceDatePicker;
    @FXML private TextField totalAmountField;
    @FXML private TextField amountPaidField;
    @FXML private TextField balanceAmountField;
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private TextArea paymentNotesArea;

    // ==========================================
    // EDIT INVOICE
    // ==========================================

    @FXML private TextField advanceAmountField;

    // Legacy fields retained for compatibility.
    @FXML private TextField finalPaymentAmountField;
    @FXML private DatePicker finalPaymentDatePicker;
    @FXML private ComboBox<String> finalPaymentMethodComboBox;

    // ==========================================
    // VIEW INVOICE
    // ==========================================

    @FXML private Label invoiceIdLabel;
    @FXML private Label orderIdLabel;
    @FXML private Label customerNameLabel;
    @FXML private Label invoiceDateLabel;

    @FXML private Label totalAmountLabel;
    @FXML private Label advanceAmountLabel;
    @FXML private Label finalPaymentAmountLabel;
    @FXML private Label finalPaymentDateLabel;
    @FXML private Label finalPaymentMethodLabel;

    @FXML private Label amountPaidLabel;
    @FXML private Label balanceAmountLabel;
    @FXML private Label paymentStatusLabel;
    @FXML private Label paymentNotesLabel;

    // ==========================================
    // PAYMENT HISTORY
    // ==========================================

    @FXML private TableView<Model> paymentHistoryTable;

    @FXML private TableColumn<Model, LocalDate> paymentDateColumn;
    @FXML private TableColumn<Model, BigDecimal> paymentAmountColumn;
    @FXML private TableColumn<Model, String> paymentMethodColumn;
    @FXML private TableColumn<Model, String> paymentNotesColumn;

    // ==========================================
    // ADD PAYMENT POPUP
    // ==========================================

    @FXML private TextField paymentInvoiceIdField;
    @FXML private TextField paymentCustomerNameField;
    @FXML private TextField paymentTotalAmountField;
    @FXML private TextField paymentAlreadyPaidField;
    @FXML private TextField paymentBalanceField;

    @FXML private TextField individualPaymentAmountField;
    @FXML private DatePicker individualPaymentDatePicker;
    @FXML private ComboBox<String> individualPaymentMethodComboBox;
    @FXML private TextArea individualPaymentNotesArea;

    @FXML private Button addPaymentButton;
    @FXML private Button cancelPaymentButton;
    @FXML private Button savePaymentButton;

    // ==========================================
    // INITIALIZE
    // ==========================================

    @FXML
    private void initialize() {

        if (billingTable != null) {
            configureTable();
            loadInvoices();
        }

        // Advance method is unknown in existing order records.
        // Do not allow the user to select a false payment method.
        if (paymentMethodComboBox != null) {

            paymentMethodComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Advance (method not recorded)"
                    )
            );

            paymentMethodComboBox.setDisable(true);
        }

        if (finalPaymentMethodComboBox != null) {

            finalPaymentMethodComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Cash",
                            "UPI",
                            "Card",
                            "Bank Transfer"
                    )
            );
        }

        if (individualPaymentMethodComboBox != null) {

            individualPaymentMethodComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Cash",
                            "UPI",
                            "Card",
                            "Bank Transfer"
                    )
            );
        }

        if (invoiceDatePicker != null) {
            invoiceDatePicker.setValue(LocalDate.now());
        }

        if (individualPaymentDatePicker != null) {
            individualPaymentDatePicker.setValue(LocalDate.now());
        }

        if (totalAmountField != null && amountPaidField != null) {

            totalAmountField.setEditable(false);
            amountPaidField.setEditable(false);

            totalAmountField.textProperty().addListener(
                    (obs, oldValue, newValue) -> calculateBalance()
            );

            amountPaidField.textProperty().addListener(
                    (obs, oldValue, newValue) -> calculateBalance()
            );
        }

        if (advanceAmountField != null) {
            advanceAmountField.setEditable(false);
        }

        if (orderComboBox != null) {

            loadAvailableOrders();

            orderComboBox.setOnAction(
                    event -> handleOrderSelection()
            );
        }

        if (finalPaymentAmountField != null) {
            finalPaymentAmountField.setEditable(false);
        }

        if (finalPaymentDatePicker != null) {
            finalPaymentDatePicker.setDisable(true);
        }

        if (finalPaymentMethodComboBox != null) {
            finalPaymentMethodComboBox.setDisable(true);
        }

        if (paymentHistoryTable != null) {
            configurePaymentHistoryTable();
        }
    }

    // ==========================================
    // CONFIGURE BILLING TABLE
    // ==========================================

    private void configureTable() {

        billIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("invoiceId")
        );

        billCustomerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        billOrderColumn.setCellValueFactory(
                new PropertyValueFactory<>("orderId")
        );

        billDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("invoiceDate")
        );

        billAmountColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount")
        );

        billPaidColumn.setCellValueFactory(
                new PropertyValueFactory<>("amountPaid")
        );

        billBalanceColumn.setCellValueFactory(
                new PropertyValueFactory<>("balanceAmount")
        );

        billStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("paymentStatus")
        );

        configureActionColumn();
    }

    // ==========================================
    // CONFIGURE PAYMENT HISTORY TABLE
    // ==========================================

    private void configurePaymentHistoryTable() {

        paymentDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("individualPaymentDate")
        );

        paymentAmountColumn.setCellValueFactory(
                new PropertyValueFactory<>("individualPaymentAmount")
        );

        paymentMethodColumn.setCellValueFactory(
                new PropertyValueFactory<>("individualPaymentMethod")
        );

        paymentNotesColumn.setCellValueFactory(
                new PropertyValueFactory<>("individualPaymentNotes")
        );
    }

    // ==========================================
    // ACTION COLUMN
    // ==========================================

    private void configureActionColumn() {

        billActionsColumn.setCellFactory(column -> new TableCell<>() {

            private final Button viewButton = new Button("View");
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");

            private final HBox buttons = new HBox(
                    8, viewButton, editButton, deleteButton
            );

            {
                viewButton.setOnAction(event -> {
                    Model model = getTableView()
                            .getItems().get(getIndex());

                    openViewBill(model);
                });

                editButton.setOnAction(event -> {
                    Model model = getTableView()
                            .getItems().get(getIndex());

                    openEditBill(model);
                });

                deleteButton.setOnAction(event -> {
                    Model model = getTableView()
                            .getItems().get(getIndex());

                    deleteInvoice(model);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                setGraphic(empty ? null : buttons);
            }
        });
    }

    // ==========================================
    // LOAD INVOICES
    // ==========================================

    private void loadInvoices() {

        if (billingTable == null) {
            return;
        }

        try {

            List<Model> invoices = service.viewInvoices();

            billingTable.setItems(
                    FXCollections.observableArrayList(invoices)
            );

            updateSummary(invoices);

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to load invoices", e.getMessage());
        }
    }

    // ==========================================
    // UPDATE SUMMARY
    // ==========================================

    private void updateSummary(List<Model> invoices) {

        if (totalInvoicesLabel == null) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal received = BigDecimal.ZERO;
        BigDecimal outstanding = BigDecimal.ZERO;

        for (Model model : invoices) {

            total = total.add(
                    zeroIfNull(model.getTotalAmount())
            );

            received = received.add(
                    zeroIfNull(model.getAmountPaid())
            );

            outstanding = outstanding.add(
                    zeroIfNull(model.getBalanceAmount())
            );
        }

        totalInvoicesLabel.setText(
                String.valueOf(invoices.size())
        );

        summaryTotalAmountLabel.setText(
                total.toPlainString()
        );

        amountReceivedLabel.setText(
                received.toPlainString()
        );

        outstandingBalanceLabel.setText(
                outstanding.toPlainString()
        );
    }

    // ==========================================
    // SEARCH
    // ==========================================

    @FXML
    private void handleSearchBill() {

        String keyword = billSearchField.getText();

        if (keyword == null || keyword.trim().isEmpty()) {
            loadInvoices();
            return;
        }

        try {

            List<Model> invoices =
                    service.searchInvoices(keyword.trim());

            billingTable.setItems(
                    FXCollections.observableArrayList(invoices)
            );

            // Summary always displays all invoices.
            updateSummary(service.viewInvoices());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Search failed", e.getMessage());
        }
    }

    // ==========================================
    // CREATE INVOICE
    // ==========================================

    @FXML
    private void handleCreateBill() {

        openPopup("/Billing/addBill.fxml", "Create Invoice");
    }

    // ==========================================
    // LOAD AVAILABLE ORDERS
    // ==========================================

    private void loadAvailableOrders() {

        if (orderComboBox == null) {
            return;
        }

        try {

            orderComboBox.setItems(
                    FXCollections.observableArrayList(
                            service.getAvailableOrders()
                    )
            );

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to load orders", e.getMessage());
        }
    }

    // ==========================================
    // ORDER SELECTION
    // ==========================================

    private void handleOrderSelection() {

        Dao.OrderOption selectedOrder =
                orderComboBox.getValue();

        if (selectedOrder == null) {
            return;
        }

        customerNameField.setText(
                selectedOrder.getCustomerName()
        );

        totalAmountField.setText(
                selectedOrder.getTotalAmount().toPlainString()
        );

        amountPaidField.setText(
                selectedOrder.getAdvanceAmount().toPlainString()
        );

        if (selectedOrder.getAdvanceAmount()
                .compareTo(BigDecimal.ZERO) > 0) {

            paymentMethodComboBox.setValue(
                    "Advance (method not recorded)"
            );

        } else {

            paymentMethodComboBox.setValue(null);
        }

        calculateBalance();
    }

    // ==========================================
    // CALCULATE BALANCE
    // ==========================================

    private void calculateBalance() {

        if (totalAmountField == null
                || amountPaidField == null
                || balanceAmountField == null) {
            return;
        }

        try {

            BigDecimal total = new BigDecimal(
                    totalAmountField.getText().trim()
            );

            BigDecimal paid = new BigDecimal(
                    amountPaidField.getText().trim()
            );

            balanceAmountField.setText(
                    total.subtract(paid).toPlainString()
            );

        } catch (Exception e) {

            balanceAmountField.clear();
        }
    }

    // ==========================================
    // SAVE INVOICE
    // ==========================================

    @FXML
    private void handleSaveBill() {

        try {

            Dao.OrderOption selectedOrder =
                    orderComboBox.getValue();

            if (selectedOrder == null) {
                showWarning("Please select an order.");
                return;
            }

            if (invoiceDatePicker.getValue() == null) {
                showWarning("Please select the invoice date.");
                return;
            }

            BigDecimal total = new BigDecimal(
                    totalAmountField.getText().trim()
            );

            BigDecimal paid = new BigDecimal(
                    amountPaidField.getText().trim()
            );

            if (paid.compareTo(
                    selectedOrder.getAdvanceAmount()) < 0) {

                showWarning(
                        "Paid amount cannot be less than the advance already received."
                );

                return;
            }

            Model model = new Model();

            model.setOrderId(selectedOrder.getOrderId());

            model.setCustomerName(
                    selectedOrder.getCustomerName()
            );

            model.setInvoiceDate(
                    invoiceDatePicker.getValue()
            );

            model.setTotalAmount(total);

            model.setAmountPaid(paid);

            model.setFinalPaymentAmount(BigDecimal.ZERO);
            model.setFinalPaymentDate(null);
            model.setFinalPaymentMethod(null);

            model.setPaymentMethod(
                    paymentMethodComboBox.getValue()
            );

            model.setPaymentNotes(
                    paymentNotesArea.getText()
            );

            boolean saved = service.saveInvoice(model);

            if (saved) {

                showInformation("Invoice created successfully.");

                closePopup();

            } else {

                showWarning("Invoice was not saved.");
            }

        } catch (NumberFormatException e) {

            showWarning("Enter valid amount values.");

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to save invoice", e.getMessage());
        }
    }

    // ==========================================
    // VIEW INVOICE
    // ==========================================

    private void openViewBill(Model model) {

        selectedInvoice = model;

        openPopup("/Billing/viewBill.fxml", "Invoice Details");
    }

    private void setViewBillData(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null) {
            return;
        }

        selectedInvoice = model;

        invoiceIdLabel.setText(
                
                String.valueOf(model.getInvoiceId())
        );

        orderIdLabel.setText(
                String.valueOf(model.getOrderId())
        );

        customerNameLabel.setText(
                safeText(model.getCustomerName())
        );

        invoiceDateLabel.setText(
                model.getInvoiceDate() == null
                        ? "-"
                        : model.getInvoiceDate().toString()
        );

        totalAmountLabel.setText(
                zeroIfNull(model.getTotalAmount()).toPlainString()
        );

        amountPaidLabel.setText(
                zeroIfNull(model.getAmountPaid()).toPlainString()
        );

        balanceAmountLabel.setText(
                zeroIfNull(model.getBalanceAmount()).toPlainString()
        );

        paymentStatusLabel.setText(
                safeText(model.getPaymentStatus())
        );

        paymentNotesLabel.setText(
                safeText(model.getPaymentNotes())
        );

        if (finalPaymentAmountLabel != null) {
            finalPaymentAmountLabel.setText("-");
        }

        if (finalPaymentDateLabel != null) {
            finalPaymentDateLabel.setText("-");
        }

        if (finalPaymentMethodLabel != null) {
            finalPaymentMethodLabel.setText("-");
        }

        // Load history once and calculate original advance.
        List<Model> history =
                service.getPaymentHistory(model.getInvoiceId());

        BigDecimal advance = calculateOpeningAdvance(history);

        advanceAmountLabel.setText(
                advance.toPlainString()
        );

        if (paymentHistoryTable != null) {

            paymentHistoryTable.setItems(
                    FXCollections.observableArrayList(history)
            );
        }

        if (addPaymentButton != null) {

            boolean fullyPaid =
                    zeroIfNull(model.getBalanceAmount())
                            .compareTo(BigDecimal.ZERO) <= 0;

            addPaymentButton.setDisable(fullyPaid);
        }
    }

    // ==========================================
    // CALCULATE ORIGINAL ADVANCE
    // ==========================================

    private BigDecimal calculateOpeningAdvance(List<Model> history) {

        BigDecimal advance = BigDecimal.ZERO;

        for (Model payment : history) {

            if ("Advance (method not recorded)".equals(
                    payment.getIndividualPaymentMethod())) {

                advance = advance.add(
                        zeroIfNull(
                                payment.getIndividualPaymentAmount()
                        )
                );
            }
        }

        return advance;
    }

    // ==========================================
    // LOAD PAYMENT HISTORY
    // ==========================================

    private void loadPaymentHistory(int invoiceId) {

        if (paymentHistoryTable == null) {
            return;
        }

        try {

            List<Model> history =
                    service.getPaymentHistory(invoiceId);

            paymentHistoryTable.setItems(
                    FXCollections.observableArrayList(history)
            );

        } catch (SQLException | ClassNotFoundException e) {

            showError(
                    "Unable to load payment history",
                    e.getMessage()
            );
        }
    }

    // ==========================================
    // EDIT INVOICE
    // ==========================================

    private void openEditBill(Model model) {

        selectedInvoice = model;

        openPopup("/Billing/editBill.fxml", "Edit Invoice");
    }

    private void setEditBillData(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null) {
            return;
        }

        selectedInvoice = model;

        Dao.OrderOption orderDetails =
                service.getOrderDetails(model.getOrderId());

        if (orderDetails == null) {

            throw new IllegalArgumentException(
                    "Order details could not be found."
            );
        }

        invoiceIdField.setText(
                String.valueOf(model.getInvoiceId())
        );

        orderComboBox.getItems().clear();
        orderComboBox.getItems().add(orderDetails);
        orderComboBox.setValue(orderDetails);
        orderComboBox.setDisable(true);

        customerNameField.setText(
                safeText(model.getCustomerName())
        );

        invoiceDatePicker.setValue(model.getInvoiceDate());

        totalAmountField.setText(
                zeroIfNull(model.getTotalAmount()).toPlainString()
        );

        // Calculate original advance from payment history.
        List<Model> history =
                service.getPaymentHistory(model.getInvoiceId());

        BigDecimal advance = calculateOpeningAdvance(history);

        advanceAmountField.setText(
                advance.toPlainString()
        );

        if (finalPaymentAmountField != null) {
            finalPaymentAmountField.setText("-");
            finalPaymentAmountField.setEditable(false);
        }

        if (finalPaymentDatePicker != null) {
            finalPaymentDatePicker.setValue(null);
            finalPaymentDatePicker.setDisable(true);
        }

        if (finalPaymentMethodComboBox != null) {
            finalPaymentMethodComboBox.setValue(null);
            finalPaymentMethodComboBox.setDisable(true);
        }

        balanceAmountField.setText(
                zeroIfNull(model.getBalanceAmount()).toPlainString()
        );

        paymentNotesArea.setText(
                model.getPaymentNotes() == null
                        ? ""
                        : model.getPaymentNotes()
        );
    }

    // ==========================================
    // UPDATE INVOICE
    // ==========================================

    @FXML
    private void handleUpdateBill() {

        try {

            if (selectedInvoice == null) {
                showWarning("Invoice details are missing.");
                return;
            }

            if (invoiceDatePicker.getValue() == null) {
                showWarning("Please select the invoice date.");
                return;
            }

            Model model = new Model();

            model.setInvoiceId(
                    Integer.parseInt(invoiceIdField.getText())
            );

            model.setOrderId(selectedInvoice.getOrderId());

            model.setCustomerName(
                    customerNameField.getText()
            );

            model.setInvoiceDate(
                    invoiceDatePicker.getValue()
            );

            // Financial values must remain unchanged.
            model.setTotalAmount(
                    selectedInvoice.getTotalAmount()
            );

            model.setAmountPaid(
                    selectedInvoice.getAmountPaid()
            );

            model.setBalanceAmount(
                    selectedInvoice.getBalanceAmount()
            );

            model.setPaymentStatus(
                    selectedInvoice.getPaymentStatus()
            );

            model.setPaymentMethod(
                    selectedInvoice.getPaymentMethod()
            );

            model.setPaymentNotes(
                    paymentNotesArea.getText()
            );

            model.setFinalPaymentAmount(
                    selectedInvoice.getFinalPaymentAmount()
            );

            model.setFinalPaymentDate(
                    selectedInvoice.getFinalPaymentDate()
            );

            model.setFinalPaymentMethod(
                    selectedInvoice.getFinalPaymentMethod()
            );

            boolean updated = service.updateInvoice(model);

            if (updated) {

                showInformation("Invoice updated successfully.");

                closePopup();

            } else {

                showWarning("Invoice was not updated.");
            }

        } catch (NumberFormatException e) {

            showWarning("Invalid invoice ID.");

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to update invoice", e.getMessage());
        }
    }

    // ==========================================
    // OPEN ADD PAYMENT POPUP
    // ==========================================

    @FXML
    private void handleOpenAddPayment() {

        if (selectedInvoice == null) {
            showWarning("Invoice details are missing.");
            return;
        }

        if (zeroIfNull(selectedInvoice.getBalanceAmount())
                .compareTo(BigDecimal.ZERO) <= 0) {

            showWarning("This invoice is already fully paid.");
            return;
        }

        openPopup("/Billing/AddPayment.fxml", "Add Payment");
    }

    // ==========================================
    // SET ADD PAYMENT DATA
    // ==========================================

    private void setAddPaymentData(Model model) {

        if (model == null) {
            return;
        }

        selectedInvoice = model;

        paymentInvoiceIdField.setText(
                String.valueOf(model.getInvoiceId())
        );

        paymentCustomerNameField.setText(
                safeText(model.getCustomerName())
        );

        paymentTotalAmountField.setText(
                zeroIfNull(model.getTotalAmount()).toPlainString()
        );

        paymentAlreadyPaidField.setText(
                zeroIfNull(model.getAmountPaid()).toPlainString()
        );

        paymentBalanceField.setText(
                zeroIfNull(model.getBalanceAmount()).toPlainString()
        );

        individualPaymentDatePicker.setValue(LocalDate.now());

        individualPaymentAmountField.clear();

        individualPaymentMethodComboBox.setValue(null);

        individualPaymentNotesArea.clear();
    }

    // ==========================================
    // SAVE INDIVIDUAL PAYMENT
    // ==========================================

    @FXML
    private void handleSavePayment() {

        try {

            if (selectedInvoice == null) {
                showWarning("Invoice details are missing.");
                return;
            }

            String amountText =
                    individualPaymentAmountField.getText();

            if (amountText == null || amountText.trim().isEmpty()) {

                showWarning("Please enter the payment amount.");
                return;
            }

            BigDecimal amount =
                    new BigDecimal(amountText.trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                showWarning(
                        "Payment amount must be greater than zero."
                );

                return;
            }

            LocalDate paymentDate =
                    individualPaymentDatePicker.getValue();

            if (paymentDate == null) {

                showWarning("Please select the payment date.");
                return;
            }

            String method =
                    individualPaymentMethodComboBox.getValue();

            if (method == null || method.trim().isEmpty()) {

                showWarning("Please select the payment method.");
                return;
            }

            Model payment = new Model();

            payment.setInvoiceId(
                    selectedInvoice.getInvoiceId()
            );

            payment.setIndividualPaymentAmount(amount);

            payment.setIndividualPaymentDate(paymentDate);

            payment.setIndividualPaymentMethod(method);

            payment.setIndividualPaymentNotes(
                    individualPaymentNotesArea.getText()
            );

            boolean saved = service.addPayment(payment);

            if (saved) {

                showInformation("Payment recorded successfully.");

                closePopup();

            } else {

                showWarning("Payment was not recorded.");
            }

        } catch (NumberFormatException e) {

            showWarning("Enter a valid payment amount.");

        } catch (IllegalArgumentException e) {

            showWarning(e.getMessage());

        } catch (SQLException | ClassNotFoundException e) {

            showError("Unable to save payment", e.getMessage());
        }
    }

    // ==========================================
    // DELETE INVOICE
    // ==========================================

    private void deleteInvoice(Model model) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Invoice");

        alert.setHeaderText(
                "Delete Invoice #" + model.getInvoiceId()
        );

        alert.setContentText(
                "Are you sure you want to delete this invoice?"
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    boolean deleted = service.deleteInvoice(
                            model.getInvoiceId()
                    );

                    if (deleted) {

                        showInformation(
                                "Invoice deleted successfully."
                        );

                        loadInvoices();

                    } else {

                        showWarning("Invoice was not deleted.");
                    }

                } catch (SQLException e) {

                    if ("23503".equals(e.getSQLState())) {

                        showWarning(
                                "This invoice has payment history and cannot be deleted."
                        );

                    } else {

                        showError(
                                "Unable to delete invoice",
                                e.getMessage()
                        );
                    }

                } catch (ClassNotFoundException e) {

                    showError(
                            "Unable to delete invoice",
                            e.getMessage()
                    );
                }
            }
        });
    }

    // ==========================================
    // POPUP LOADING
    // ==========================================

    private void openPopup(String fxmlPath, String title) {

        try {

            URL location = getClass().getResource(fxmlPath);

            if (location == null) {

                showError(
                        "FXML file not found",
                        "Unable to locate: " + fxmlPath
                );

                return;
            }

            FXMLLoader loader = new FXMLLoader(location);

            Parent root = loader.load();

            BillingController controller =
                    loader.getController();

            if (fxmlPath.endsWith("viewBill.fxml")) {
                controller.setViewBillData(selectedInvoice);
            }

            if (fxmlPath.endsWith("editBill.fxml")) {
                controller.setEditBillData(selectedInvoice);
            }

            if (fxmlPath.endsWith("AddPayment.fxml")) {
                controller.setAddPaymentData(selectedInvoice);
            }

            Stage stage = new Stage();

            stage.setTitle(title);

            stage.setScene(new Scene(root));

            stage.initModality(Modality.APPLICATION_MODAL);

            Window owner = getCurrentWindow();

            if (owner != null) {
                stage.initOwner(owner);
            }

            stage.showAndWait();

            // Refresh main billing table after popup closes.
            if (billingTable != null) {
                loadInvoices();
            }

            // Refresh invoice and history after Add Payment closes.
            if (paymentHistoryTable != null
                    && fxmlPath.endsWith("AddPayment.fxml")
                    && selectedInvoice != null) {

                Model refreshedInvoice =
                        findInvoice(selectedInvoice.getInvoiceId());

                if (refreshedInvoice != null) {

                    selectedInvoice = refreshedInvoice;

                    setViewBillData(refreshedInvoice);
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "Unable to open " + title,
                    e.getMessage()
            );
        }
    }

    // ==========================================
    // FIND REFRESHED INVOICE
    // ==========================================

    private Model findInvoice(int invoiceId)
            throws SQLException, ClassNotFoundException {

        List<Model> invoices = service.viewInvoices();

        for (Model invoice : invoices) {

            if (invoice.getInvoiceId() == invoiceId) {
                return invoice;
            }
        }

        return null;
    }

    // ==========================================
    // GET CURRENT WINDOW
    // ==========================================

    private Window getCurrentWindow() {

        Node[] nodes = {
            billingTable,
            invoiceIdField,
            invoiceIdLabel,
            paymentInvoiceIdField
        };

        for (Node node : nodes) {

            if (node != null && node.getScene() != null) {

                return node.getScene().getWindow();
            }
        }

        return null;
    }

    // ==========================================
    // CLOSE POPUPS
    // ==========================================

    @FXML
    private void handleCloseBill() {
        closePopup();
    }

    @FXML
    private void handleCancelBill() {
        closePopup();
    }

    @FXML
    private void handleCancelPayment() {
        closePopup();
    }

    private void closePopup() {

        Window window = getCurrentWindow();

        if (window instanceof Stage) {
            ((Stage) window).close();
        }
    }

    // ==========================================
    // SIDEBAR NAVIGATION
    // ==========================================

    private void navigate(ActionEvent event, String path) {

        try {

            URL location = getClass().getResource(path);

            if (location == null) {

                showError(
                        "Navigation failed",
                        "FXML file not found: " + path
                );

                return;
            }

            Parent root = FXMLLoader.load(location);

            Stage stage = (Stage) ((Node)
                    event.getSource()).getScene().getWindow();

            stage.setScene(new Scene(root));

            stage.show();

        } catch (IOException e) {

            showError("Navigation failed", e.getMessage());
        }
    }

    @FXML
    private void handleDashboard(ActionEvent event) {
        navigate(event, "/Dashboard/dash.fxml");
    }

    @FXML
    private void handleCustomers(ActionEvent event) {
        navigate(event, "/Customer/customer.fxml");
    }

    @FXML
    private void handleMeasurements(ActionEvent event) {
        navigate(event, "/Measurements/measurements.fxml");
    }

    @FXML
    private void handleTailoring(ActionEvent event) {
        navigate(event, "/Tailoring/tailoring.fxml");
    }

    @FXML
    private void handleInventory(ActionEvent event) {
        navigate(event, "/Inventory/Inventory.fxml");
    }

    @FXML
    private void handleOrders(ActionEvent event) {
        navigate(event, "/Orders/orders.fxml");
    }

    @FXML
    private void handleReports(ActionEvent event) {
        navigate(event, "/Reports/reports.fxml");
    }

    @FXML
    private void handleSettings(ActionEvent event) {
        navigate(event, "/Settings/settings.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        navigate(event, "/botique/FXMLDocument.fxml");
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private BigDecimal zeroIfNull(BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value;
    }

    private String safeText(String value) {

        return value == null || value.trim().isEmpty()
                ? "-"
                : value;
    }

    // ==========================================
    // ALERT METHODS
    // ==========================================

    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Billing");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Billing");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Billing Error");

        alert.setHeaderText(title);

        alert.setContentText(
                message == null
                        ? "Unknown error occurred."
                        : message
        );

        alert.showAndWait();
    }
}
