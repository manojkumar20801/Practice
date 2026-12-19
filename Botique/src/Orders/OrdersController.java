
package Orders;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class OrdersController implements Initializable {

    // ADD / EDIT ORDER FIELDS
    @FXML private ComboBox<String> orderCategoryComboBox;
    @FXML private ComboBox<Customer.Model> customerComboBox;
    @FXML private DatePicker orderDatePicker;
    @FXML private DatePicker deliveryDatePicker;
    @FXML private ComboBox<String> orderTypeComboBox;
    @FXML private ComboBox<String> orderStatusComboBox;
    @FXML private TextField advanceAmountField;
    @FXML private TextField totalAmountField;
    @FXML private TextArea orderDescriptionArea;

    // PRODUCT SELECTION FIELDS
    @FXML private VBox productSelectionSection;
    @FXML private ComboBox<Inventory.Model> productComboBox;
    @FXML private TextField productQuantityField;
    @FXML private TableView<Model> orderItemsTable;

    @FXML private TableColumn<Model, String> itemProductColumn;
    @FXML private TableColumn<Model, Integer> itemQuantityColumn;
    @FXML private TableColumn<Model, BigDecimal> itemPriceColumn;
    @FXML private TableColumn<Model, BigDecimal> itemTotalColumn;

    @FXML private Button addProductButton;
    @FXML private Button removeProductButton;

    // EDIT ORDER FIELD
    @FXML private TextField orderIdField;

    // MAIN SCREEN FIELDS
    @FXML private Label totalOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label inProgressOrdersLabel;
    @FXML private Label readyDeliveryLabel;

    @FXML private TextField orderSearchField;
    @FXML private TableView<Model> ordersTable;

    @FXML private TableColumn<Model, Integer> orderIdColumn;
    @FXML private TableColumn<Model, String> customerNameColumn;
    @FXML private TableColumn<Model, LocalDate> orderDateColumn;
    @FXML private TableColumn<Model, LocalDate> deliveryDateColumn;
    @FXML private TableColumn<Model, String> orderTypeColumn;
    @FXML private TableColumn<Model, String> orderStatusColumn;
    @FXML private TableColumn<Model, BigDecimal> orderAmountColumn;
    @FXML private TableColumn<Model, Void> orderActionsColumn;

    // VIEW ORDER POPUP LABELS
    @FXML private Label orderIdLabel;
    @FXML private Label customerNameLabel;
    @FXML private Label orderDateLabel;
    @FXML private Label deliveryDateLabel;
    @FXML private Label orderTypeLabel;
    @FXML private Label orderStatusLabel;
    @FXML private Label advanceAmountLabel;
    @FXML private Label totalAmountLabel;
    @FXML private Label orderDescriptionLabel;
    @FXML private Label orderCategoryLabel;

    // VIEW ORDER ITEMS TABLE
    @FXML private TableView<Model> viewOrderItemsTable;
    @FXML private TableColumn<Model, String> viewItemProductColumn;
    @FXML private TableColumn<Model, Integer> viewItemQuantityColumn;
    @FXML private TableColumn<Model, BigDecimal> viewItemPriceColumn;
    @FXML private TableColumn<Model, BigDecimal> viewItemTotalColumn;

    private final Service service = new Service();

    private final ObservableList<Model> selectedOrderItems =
            FXCollections.observableArrayList();

    // INITIALIZE
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        if (ordersTable != null) {
            configureOrdersTable();
            loadOrders();
        }

        if (customerComboBox != null) {
            loadCustomers();
        }

        if (orderCategoryComboBox != null) {

            orderCategoryComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Tailoring",
                            "Product Sale"
                    )
            );

            orderCategoryComboBox.setValue("Tailoring");

            orderCategoryComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) -> {

                        if (oldValue != null
                                && newValue != null
                                && !oldValue.equals(newValue)
                                && productSelectionSection != null
                                && orderItemsTable != null) {

                            selectedOrderItems.clear();
                            orderItemsTable.refresh();

                            if (totalAmountField != null) {
                                totalAmountField.clear();
                            }
                        }

                        configureOrderTypes(newValue);
                        updateProductSelectionSection();
                    }
            );
        }

        if (orderStatusComboBox != null) {
            orderStatusComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Pending",
                            "In Progress",
                            "Ready for Delivery",
                            "Delivered",
                            "Cancelled"
                    )
            );
        }

        if (productComboBox != null) {
            configureProductSelection();
            loadInventoryProducts();
        }

        if (orderItemsTable != null) {
            configureOrderItemsTable();
            orderItemsTable.setItems(selectedOrderItems);
        }

        if (viewOrderItemsTable != null) {
            configureViewOrderItemsTable();
        }

        if (orderCategoryComboBox != null) {
            configureOrderTypes(orderCategoryComboBox.getValue());
        }

        updateProductSelectionSection();
    }

    // CONFIGURE ORDER TYPES
    private void configureOrderTypes(String category) {

        if (orderTypeComboBox == null) {
            return;
        }

        if ("Product Sale".equals(category)) {

            orderTypeComboBox.setItems(
                    FXCollections.observableArrayList("Product Sale")
            );

            orderTypeComboBox.setValue("Product Sale");

        } else {

            orderTypeComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Blouse",
                            "Chudithar",
                            "Saree",
                            "Alteration",
                            "Other"
                    )
            );

            if (!orderTypeComboBox.getItems().contains(
                    orderTypeComboBox.getValue())) {

                orderTypeComboBox.setValue(null);
            }
        }
    }

    // UPDATE PRODUCT SECTION
    private void updateProductSelectionSection() {

        if (productSelectionSection == null) {
            return;
        }

        productSelectionSection.setVisible(true);
        productSelectionSection.setManaged(true);

        if (totalAmountField != null
                && orderCategoryComboBox != null) {

            boolean productSale =
                    "Product Sale".equals(
                            orderCategoryComboBox.getValue()
                    );

            totalAmountField.setEditable(!productSale);

            if (productSale) {
                updateProductSaleTotal();
            }
        }
    }

    // CONFIGURE PRODUCT DROPDOWN
    private void configureProductSelection() {

        if (productComboBox == null) {
            return;
        }

        productComboBox.setConverter(
                new StringConverter<Inventory.Model>() {

            @Override
            public String toString(Inventory.Model product) {

                if (product == null) {
                    return "";
                }

                return product.getProductName()
                        + " | Stock: " + product.getQuantity()
                        + " | Price: " + product.getUnitPrice();
            }

            @Override
            public Inventory.Model fromString(String value) {
                return null;
            }
        });
    }

    // LOAD INVENTORY PRODUCTS
    private void loadInventoryProducts() {

        if (productComboBox == null) {
            return;
        }

        try {
            Inventory.Dao inventoryDao = new Inventory.Dao();

            List<Inventory.Model> products =
                    inventoryDao.getAllProducts();

            productComboBox.setItems(
                    FXCollections.observableArrayList(products)
            );

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Inventory Loading Error",
                    "Unable to load inventory products.\n"
                    + e.getMessage()
            );
        }
    }

    // CONFIGURE ADD ORDER ITEMS TABLE
    private void configureOrderItemsTable() {

        if (itemProductColumn != null) {
            itemProductColumn.setCellValueFactory(
                    new PropertyValueFactory<>("productName")
            );
        }

        if (itemQuantityColumn != null) {
            itemQuantityColumn.setCellValueFactory(
                    new PropertyValueFactory<>("quantity")
            );
        }

        if (itemPriceColumn != null) {
            itemPriceColumn.setCellValueFactory(
                    new PropertyValueFactory<>("unitPrice")
            );
        }

        if (itemTotalColumn != null) {
            itemTotalColumn.setCellValueFactory(
                    new PropertyValueFactory<>("lineTotal")
            );
        }
    }

    // CONFIGURE VIEW ORDER ITEMS TABLE
    private void configureViewOrderItemsTable() {

        if (viewItemProductColumn != null) {
            viewItemProductColumn.setCellValueFactory(
                    new PropertyValueFactory<>("productName")
            );
        }

        if (viewItemQuantityColumn != null) {
            viewItemQuantityColumn.setCellValueFactory(
                    new PropertyValueFactory<>("quantity")
            );
        }

        if (viewItemPriceColumn != null) {
            viewItemPriceColumn.setCellValueFactory(
                    new PropertyValueFactory<>("unitPrice")
            );
        }

        if (viewItemTotalColumn != null) {
            viewItemTotalColumn.setCellValueFactory(
                    new PropertyValueFactory<>("lineTotal")
            );
        }
    }

    // ADD PRODUCT
    @FXML
    private void handleAddProduct(ActionEvent event) {

        if (productComboBox == null
                || productComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Product Required",
                    "Please select an inventory product."
            );
            return;
        }

        if (productQuantityField == null
                || productQuantityField.getText().trim().isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Quantity Required",
                    "Please enter product quantity."
            );
            return;
        }

        Inventory.Model selectedProduct =
                productComboBox.getValue();

        int requestedQuantity;

        try {
            requestedQuantity = Integer.parseInt(
                    productQuantityField.getText().trim()
            );

            if (requestedQuantity <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Quantity",
                    "Enter a valid quantity greater than zero."
            );
            return;
        }

        int availableStock = selectedProduct.getQuantity();

        if (availableStock <= 0) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Out of Stock",
                    "This product is currently out of stock."
            );
            return;
        }

        Model existingItem = null;

        for (Model item : selectedOrderItems) {

            if (item.getProductId()
                    == selectedProduct.getProductId()) {

                existingItem = item;
                break;
            }
        }

        int finalQuantity = requestedQuantity;

        if (existingItem != null) {
            finalQuantity += existingItem.getQuantity();
        }

        if (finalQuantity > availableStock) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Insufficient Stock",
                    "Available stock: " + availableStock
            );
            return;
        }

        BigDecimal unitPrice = selectedProduct.getUnitPrice();

        if (unitPrice == null
                || unitPrice.compareTo(BigDecimal.ZERO) < 0) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Invalid Product Price",
                    "The selected product has an invalid price."
            );
            return;
        }

        BigDecimal lineTotal = unitPrice.multiply(
                BigDecimal.valueOf(finalQuantity)
        );

        if (existingItem != null) {

            existingItem.setQuantity(finalQuantity);
            existingItem.setLineTotal(lineTotal);

        } else {

            Model item = new Model();

            item.setProductId(selectedProduct.getProductId());
            item.setProductName(selectedProduct.getProductName());
            item.setCategory(selectedProduct.getCategory());
            item.setSize(selectedProduct.getSize());
            item.setAvailableStock(availableStock);
            item.setQuantity(requestedQuantity);
            item.setUnitPrice(unitPrice);

            item.setLineTotal(
                    unitPrice.multiply(
                            BigDecimal.valueOf(requestedQuantity)
                    )
            );

            selectedOrderItems.add(item);
        }

        if (orderItemsTable != null) {
            orderItemsTable.refresh();
        }

        updateProductSaleTotal();

        productComboBox.getSelectionModel().clearSelection();
        productQuantityField.clear();
    }

    // REMOVE PRODUCT
    @FXML
    private void handleRemoveProduct(ActionEvent event) {

        if (orderItemsTable == null) {
            return;
        }

        Model selectedItem =
                orderItemsTable.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Product Selected",
                    "Select a product from the table to remove."
            );
            return;
        }

        selectedOrderItems.remove(selectedItem);
        orderItemsTable.refresh();

        updateProductSaleTotal();
    }

    // UPDATE PRODUCT SALE TOTAL
    private void updateProductSaleTotal() {

        if (totalAmountField == null
                || orderCategoryComboBox == null) {
            return;
        }

        if (!"Product Sale".equals(
                orderCategoryComboBox.getValue())) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Model item : selectedOrderItems) {

            if (item.getLineTotal() != null) {
                total = total.add(item.getLineTotal());
            }
        }

        totalAmountField.setText(total.toPlainString());
    }

    // CONFIGURE MAIN ORDERS TABLE
    private void configureOrdersTable() {

        if (orderIdColumn != null) {
            orderIdColumn.setCellValueFactory(
                    new PropertyValueFactory<>("orderId")
            );
        }

        if (customerNameColumn != null) {
            customerNameColumn.setCellValueFactory(
                    new PropertyValueFactory<>("customerName")
            );
        }

        if (orderDateColumn != null) {
            orderDateColumn.setCellValueFactory(
                    new PropertyValueFactory<>("orderDate")
            );
        }

        if (deliveryDateColumn != null) {
            deliveryDateColumn.setCellValueFactory(
                    new PropertyValueFactory<>("deliveryDate")
            );
        }

        if (orderTypeColumn != null) {
            orderTypeColumn.setCellValueFactory(
                    new PropertyValueFactory<>("orderType")
            );
        }

        if (orderStatusColumn != null) {
            orderStatusColumn.setCellValueFactory(
                    new PropertyValueFactory<>("orderStatus")
            );
        }

        if (orderAmountColumn != null) {
            orderAmountColumn.setCellValueFactory(
                    new PropertyValueFactory<>("totalAmount")
            );
        }

        if (orderActionsColumn != null) {

            orderActionsColumn.setCellFactory(column ->
                    new TableCell<Model, Void>() {

                private final Button viewButton =
                        new Button("View");

                private final Button editButton =
                        new Button("Edit");

                private final Button deleteButton =
                        new Button("Delete");

                private final HBox actionBox =
                        new HBox(
                                6,
                                viewButton,
                                editButton,
                                deleteButton
                        );

                {
                    viewButton.setStyle(
                            "-fx-background-color: #123D32;"
                            + "-fx-text-fill: white;"
                            + "-fx-background-radius: 6;"
                            + "-fx-cursor: hand;"
                    );

                    editButton.setStyle(
                            "-fx-background-color: #C6A15B;"
                            + "-fx-text-fill: #123D32;"
                            + "-fx-background-radius: 6;"
                            + "-fx-cursor: hand;"
                    );

                    deleteButton.setStyle(
                            "-fx-background-color: #A83232;"
                            + "-fx-text-fill: white;"
                            + "-fx-background-radius: 6;"
                            + "-fx-cursor: hand;"
                    );

                    viewButton.setOnAction(event -> {

                        Model order = getTableView()
                                .getItems().get(getIndex());

                        openViewOrder(order);
                    });

                    editButton.setOnAction(event -> {

                        Model order = getTableView()
                                .getItems().get(getIndex());

                        openEditOrder(order);
                    });

                    deleteButton.setOnAction(event -> {

                        Model order = getTableView()
                                .getItems().get(getIndex());

                        confirmDeleteOrder(order);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {

                    super.updateItem(item, empty);

                    setGraphic(empty ? null : actionBox);
                }
            });
        }
    }

    // LOAD ORDERS
    private void loadOrders() {

        try {
            ObservableList<Model> orders =
                    service.viewOrders();

            if (ordersTable != null) {
                ordersTable.setItems(orders);
            }

            updateSummaryCards(orders);

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Orders Loading Error",
                    e.getMessage()
            );
        }
    }

    // UPDATE SUMMARY CARDS
    private void updateSummaryCards(
            ObservableList<Model> orders) {

        int total = orders.size();
        int pending = 0;
        int inProgress = 0;
        int ready = 0;

        for (Model order : orders) {

            String status = order.getOrderStatus();

            if (status == null) {
                continue;
            }

            switch (status) {

                case "Pending":
                    pending++;
                    break;

                case "In Progress":
                    inProgress++;
                    break;

                case "Ready for Delivery":
                    ready++;
                    break;

                default:
                    break;
            }
        }

        if (totalOrdersLabel != null) {
            totalOrdersLabel.setText(String.valueOf(total));
        }

        if (pendingOrdersLabel != null) {
            pendingOrdersLabel.setText(String.valueOf(pending));
        }

        if (inProgressOrdersLabel != null) {
            inProgressOrdersLabel.setText(
                    String.valueOf(inProgress)
            );
        }

        if (readyDeliveryLabel != null) {
            readyDeliveryLabel.setText(String.valueOf(ready));
        }
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        try {
            Customer.Dao customerDao = new Customer.Dao();

            ObservableList<Customer.Model> customers =
                    customerDao.view();

            customerComboBox.setItems(customers);

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Customer Loading Error",
                    e.getMessage()
            );
        }
    }

    // OPEN VIEW ORDER
    private void openViewOrder(Model order) {

        if (order == null) {
            return;
        }

        try {
            URL resource = getClass().getResource(
                    "/Orders/viewOrder.fxml"
            );

            if (resource == null) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "FXML Error",
                        "viewOrder.fxml file not found."
                );
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            OrdersController controller = loader.getController();

            controller.setViewOrderData(order);

            Stage popup = new Stage();

            popup.initOwner(ordersTable.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Order Details");
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.centerOnScreen();
            popup.showAndWait();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "View Order Error",
                    e.getMessage()
            );
        }
    }

    // SET VIEW ORDER DATA
    private void setViewOrderData(Model order) {

        if (orderCategoryLabel != null) {
            orderCategoryLabel.setText(
                    order.getOrderCategory() == null
                    ? "Tailoring"
                    : order.getOrderCategory()
            );
        }

        if (orderIdLabel != null) {
            orderIdLabel.setText(
                    String.valueOf(order.getOrderId())
            );
        }

        if (customerNameLabel != null) {
            customerNameLabel.setText(
                    order.getCustomerName() == null
                    ? ""
                    : order.getCustomerName()
            );
        }

        if (orderDateLabel != null) {
            orderDateLabel.setText(
                    String.valueOf(order.getOrderDate())
            );
        }

        if (deliveryDateLabel != null) {
            deliveryDateLabel.setText(
                    String.valueOf(order.getDeliveryDate())
            );
        }

        if (orderTypeLabel != null) {
            orderTypeLabel.setText(order.getOrderType());
        }

        if (orderStatusLabel != null) {
            orderStatusLabel.setText(order.getOrderStatus());
        }

        if (advanceAmountLabel != null) {
            advanceAmountLabel.setText(
                    String.valueOf(order.getAdvanceAmount())
            );
        }

        if (totalAmountLabel != null) {
            totalAmountLabel.setText(
                    String.valueOf(order.getTotalAmount())
            );
        }

        if (orderDescriptionLabel != null) {

            String description = order.getOrderDescription();

            orderDescriptionLabel.setText(
                    description == null
                    || description.trim().isEmpty()
                    ? "No description"
                    : description
            );
        }

        // LOAD PRODUCT / MATERIAL ITEMS
        if (viewOrderItemsTable != null) {

            try {
                ObservableList<Model> items =
                        service.getOrderItems(order.getOrderId());

                viewOrderItemsTable.setItems(items);

            } catch (ClassNotFoundException | SQLException e) {

                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Order Items Loading Error",
                        "Unable to load order products/materials.\n"
                        + e.getMessage()
                );
            }
        }
    }

    // CLOSE VIEW POPUP
    @FXML
    private void handleCloseViewOrder(ActionEvent event) {

        Stage popup = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        popup.close();
    }

    // OPEN EDIT ORDER
    private void openEditOrder(Model order) {

        if (order == null) {
            return;
        }

        try {
            URL resource = getClass().getResource(
                    "/Orders/editOrder.fxml"
            );

            if (resource == null) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "FXML Error",
                        "editOrder.fxml file not found."
                );
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            OrdersController controller = loader.getController();

            controller.setEditOrderData(order);

            Stage popup = new Stage();

            popup.initOwner(ordersTable.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Edit Order");
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.centerOnScreen();
            popup.showAndWait();

            loadOrders();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Edit Order Error",
                    e.getMessage()
            );
        }
    }

    // SET EDIT ORDER DATA
    private void setEditOrderData(Model order) {

        if (orderIdField != null) {
            orderIdField.setText(
                    String.valueOf(order.getOrderId())
            );
        }

        if (customerComboBox != null
                && customerComboBox.getItems() != null) {

            for (Customer.Model customer :
                    customerComboBox.getItems()) {

                if (customer.getCustomerId()
                        == order.getCustomerId()) {

                    customerComboBox.setValue(customer);
                    break;
                }
            }
        }

        if (orderCategoryComboBox != null) {

            orderCategoryComboBox.setValue(
                    order.getOrderCategory() == null
                    ? "Tailoring"
                    : order.getOrderCategory()
            );

            orderCategoryComboBox.setDisable(true);
        }

        if (orderDatePicker != null) {
            orderDatePicker.setValue(order.getOrderDate());
        }

        if (deliveryDatePicker != null) {
            deliveryDatePicker.setValue(order.getDeliveryDate());
        }

        if (orderTypeComboBox != null) {
            orderTypeComboBox.setValue(order.getOrderType());
        }

        if (orderStatusComboBox != null) {
            orderStatusComboBox.setValue(order.getOrderStatus());
        }

        if (advanceAmountField != null) {
            advanceAmountField.setText(
                    String.valueOf(order.getAdvanceAmount())
            );
        }

        if (totalAmountField != null) {
            totalAmountField.setText(
                    String.valueOf(order.getTotalAmount())
            );
        }

        if (orderDescriptionArea != null) {
            orderDescriptionArea.setText(
                    order.getOrderDescription() == null
                    ? ""
                    : order.getOrderDescription()
            );
        }
    }

    // CANCEL EDIT POPUP
    @FXML
    private void handleCancelEditOrder(ActionEvent event) {

        Stage popup = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        popup.close();
    }

    // UPDATE ORDER
    @FXML
    private void handleUpdateOrder(ActionEvent event) {

        if (customerComboBox == null
                || customerComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select a customer."
            );
            return;
        }

        if (orderDatePicker == null
                || deliveryDatePicker == null
                || orderDatePicker.getValue() == null
                || deliveryDatePicker.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select both dates."
            );
            return;
        }

        LocalDate orderDate = orderDatePicker.getValue();
        LocalDate deliveryDate = deliveryDatePicker.getValue();

        if (deliveryDate.isBefore(orderDate)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Delivery date cannot be before order date."
            );
            return;
        }

        if (orderTypeComboBox == null
                || orderStatusComboBox == null
                || orderTypeComboBox.getValue() == null
                || orderStatusComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select order type and status."
            );
            return;
        }

        BigDecimal totalAmount;
        BigDecimal advanceAmount;

        try {
            totalAmount = new BigDecimal(
                    totalAmountField.getText().trim()
            );

            advanceAmount = advanceAmountField.getText().trim().isEmpty()
                    ? BigDecimal.ZERO
                    : new BigDecimal(
                            advanceAmountField.getText().trim()
                    );

            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0
                    || advanceAmount.compareTo(BigDecimal.ZERO) < 0
                    || advanceAmount.compareTo(totalAmount) > 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Amount",
                    "Check total and advance amounts."
            );
            return;
        }

        Customer.Model selectedCustomer =
                customerComboBox.getValue();

        Model order = new Model();

        try {
            order.setOrderId(
                    Integer.parseInt(orderIdField.getText().trim())
            );

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Invalid Order",
                    "Invalid order ID."
            );
            return;
        }

        order.setCustomerId(selectedCustomer.getCustomerId());
        order.setCustomerName(selectedCustomer.getCustomerName());

        order.setOrderCategory(
                orderCategoryComboBox.getValue()
        );

        order.setOrderDate(orderDate);
        order.setDeliveryDate(deliveryDate);
        order.setOrderType(orderTypeComboBox.getValue());
        order.setOrderStatus(orderStatusComboBox.getValue());
        order.setAdvanceAmount(advanceAmount);
        order.setTotalAmount(totalAmount);

        order.setOrderDescription(
                orderDescriptionArea.getText().trim()
        );

        try {
            int result = service.updateOrder(order);

            if (result > 0) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Order Updated",
                        "Order updated successfully."
                );

                Stage popup = (Stage) ((Node) event.getSource())
                        .getScene().getWindow();

                popup.close();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Update Failed",
                        "Unable to update order."
                );
            }

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // DELETE CONFIRMATION
    private void confirmDeleteOrder(Model order) {

        if (order == null) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Order");
        alert.setHeaderText("Confirm Order Deletion");

        alert.setContentText(
                "Are you sure you want to delete Order ID: "
                + order.getOrderId() + "?"
        );

        alert.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.NO
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.YES) {

            deleteOrder(order);
        }
    }

    // DELETE ORDER FROM DATABASE
    private void deleteOrder(Model order) {

        try {
            int result = service.deleteOrder(
                    order.getOrderId()
            );

            if (result > 0) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Order Deleted",
                        "Order deleted successfully."
                );

                loadOrders();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Delete Failed",
                        "Unable to delete this order."
                );
            }

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Delete Error",
                    "Unable to delete this order.\n"
                    + "Database message: " + e.getMessage()
            );
        }
    }

    // NAVIGATION
    private void navigate(
            ActionEvent event,
            String fxmlPath) throws IOException {

        URL resource = getClass().getResource(fxmlPath);

        if (resource == null) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Navigation Error",
                    "FXML file not found: " + fxmlPath
            );
            return;
        }

        Parent root = FXMLLoader.load(resource);

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    @FXML
    private void handleDashboard(ActionEvent event)
            throws IOException {
        navigate(event, "/Dashboard/dash.fxml");
    }

    @FXML
    private void handleCustomers(ActionEvent event)
            throws IOException {
        navigate(event, "/Customer/customer.fxml");
    }

    @FXML
    private void handleMeasurements(ActionEvent event)
            throws IOException {
        navigate(event, "/Measurements/measurements.fxml");
    }

    @FXML
    private void handleTailoring(ActionEvent event)
            throws IOException {
        navigate(event, "/Tailoring/tailoring.fxml");
    }

    @FXML
    private void handleInventory(ActionEvent event)
            throws IOException {
        navigate(event, "/Inventory/Inventory.fxml");
    }

    @FXML
    private void handleBilling(ActionEvent event)
            throws IOException {
        navigate(event, "/Billing/billing.fxml");
    }

    @FXML
    private void handleReports(ActionEvent event)
            throws IOException {
        navigate(event, "/Reports/reports.fxml");
    }

    @FXML
    private void handleSettings(ActionEvent event)
            throws IOException {
        navigate(event, "/Settings/settings.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event)
            throws IOException {
        navigate(event, "/botique/FXMLDocument.fxml");
    }

    // SEARCH ORDERS
    @FXML
    private void handleSearchOrder(ActionEvent event) {

        if (orderSearchField == null
                || ordersTable == null) {
            return;
        }

        String keyword = orderSearchField.getText().trim();

        try {
            ObservableList<Model> results =
                    service.searchOrders(keyword);

            ordersTable.setItems(results);

            // Summary cards retain the full order counts.
            // Search filtering affects only the table.

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Search Error",
                    e.getMessage()
            );
        }
    }

    // OPEN ADD ORDER POPUP
    @FXML
    private void handleAddOrder(ActionEvent event) {

        try {
            URL resource = getClass().getResource(
                    "/Orders/addOrder.fxml"
            );

            if (resource == null) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "FXML Error",
                        "addOrder.fxml file not found."
                );
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            Stage popup = new Stage();

            Stage owner = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            popup.initOwner(owner);
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Create New Order");

            Scene scene = new Scene(root);
            popup.setScene(scene);

            popup.setResizable(false);

            // GET AVAILABLE SCREEN SIZE
            Rectangle2D screenBounds =
                    Screen.getPrimary().getVisualBounds();

            // SET POPUP WIDTH
            double popupWidth = Math.min(
                    780,
                    screenBounds.getWidth() - 40
            );

            // SET POPUP HEIGHT
            double popupHeight = Math.min(
                    720,
                    screenBounds.getHeight() - 40
            );

            popup.setWidth(popupWidth);
            popup.setHeight(popupHeight);

            // CENTER POPUP
            popup.centerOnScreen();

            popup.showAndWait();

            // REFRESH ORDERS AFTER POPUP CLOSES
            loadOrders();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Unable to Open Add Order",
                    e.getMessage()
            );
        }
    }

    // CANCEL ADD ORDER
    @FXML
    private void handleCancelOrder(ActionEvent event) {

        Stage popup = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        popup.close();
    }

    // SAVE NEW ORDER
    @FXML
    private void handleSaveOrder(ActionEvent event) {

        if (customerComboBox == null
                || customerComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select a customer."
            );
            return;
        }

        if (orderCategoryComboBox == null
                || orderCategoryComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select order category."
            );
            return;
        }

        String category = orderCategoryComboBox.getValue();

        if ("Product Sale".equals(category)
                && selectedOrderItems.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Products Required",
                    "Add at least one product for a Product Sale order."
            );
            return;
        }

        if (orderDatePicker == null
                || deliveryDatePicker == null
                || orderDatePicker.getValue() == null
                || deliveryDatePicker.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select both order date and delivery date."
            );
            return;
        }

        LocalDate orderDate = orderDatePicker.getValue();
        LocalDate deliveryDate = deliveryDatePicker.getValue();

        if (deliveryDate.isBefore(orderDate)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Delivery date cannot be before order date."
            );
            return;
        }

        if (orderTypeComboBox == null
                || orderStatusComboBox == null
                || orderTypeComboBox.getValue() == null
                || orderStatusComboBox.getValue() == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select order type and status."
            );
            return;
        }

        BigDecimal totalAmount;
        BigDecimal advanceAmount;

        try {
            totalAmount = new BigDecimal(
                    totalAmountField.getText().trim()
            );

            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Amount",
                    "Enter a valid total amount greater than zero."
            );
            return;
        }

        try {
            String advanceText =
                    advanceAmountField.getText().trim();

            advanceAmount = advanceText.isEmpty()
                    ? BigDecimal.ZERO
                    : new BigDecimal(advanceText);

            if (advanceAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Amount",
                    "Enter a valid advance amount."
            );
            return;
        }

        if (advanceAmount.compareTo(totalAmount) > 0) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Amount",
                    "Advance amount cannot exceed total amount."
            );
            return;
        }

        Customer.Model selectedCustomer =
                customerComboBox.getValue();

        Model order = new Model();

        order.setCustomerId(selectedCustomer.getCustomerId());
        order.setCustomerName(selectedCustomer.getCustomerName());
        order.setOrderCategory(category);
        order.setOrderDate(orderDate);
        order.setDeliveryDate(deliveryDate);
        order.setOrderType(orderTypeComboBox.getValue());
        order.setOrderStatus(orderStatusComboBox.getValue());
        order.setAdvanceAmount(advanceAmount);
        order.setTotalAmount(totalAmount);

        order.setOrderDescription(
                orderDescriptionArea.getText().trim()
        );

        // ATTACH SELECTED PRODUCTS / MATERIALS
        order.setOrderItems(
                FXCollections.observableArrayList(
                        selectedOrderItems
                )
        );

        try {
            int result = service.saveOrder(order);

            if (result > 0) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Order Created",
                        "Order saved successfully."
                );

                Stage popup = (Stage) ((Node) event.getSource())
                        .getScene().getWindow();

                popup.close();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Order Not Saved",
                        "Please check order details and try again."
                );
            }

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // COMMON ALERT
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
}
