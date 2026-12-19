package Inventory;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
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

public class InventoryController implements Initializable {

    // --------------------------------------------------
    // SERVICE AND DATA
    // --------------------------------------------------

    private final Service service = new Service();

    private InventoryController parentController;

    private Model selectedProduct;
    private Model selectedCategory;

    private List<Model> allCategories = new ArrayList<>();
    private List<Model> displayedProducts = new ArrayList<>();

    private int currentPage = 1;
    private int pageSize = 10;

    private int categoryCurrentPage = 1;
    private final int categoryPageSize = 10;

    // --------------------------------------------------
    // MAIN INVENTORY FXML FIELDS
    // --------------------------------------------------

    @FXML
    private TableView<Model> inventoryTable;

    @FXML
    private TableColumn<Model, Integer> productIdColumn;

    @FXML
    private TableColumn<Model, String> productNameColumn;

    @FXML
    private TableColumn<Model, String> categoryColumn;

    @FXML
    private TableColumn<Model, String> sizeColumn;

    @FXML
    private TableColumn<Model, Integer> quantityColumn;

    @FXML
    private TableColumn<Model, BigDecimal> priceColumn;

    @FXML
    private TableColumn<Model, Void> actionsColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Label totalProductsValue;

    @FXML
    private Label availableStockValue;

    @FXML
    private Label lowStockValue;

    @FXML
    private Label outOfStockValue;

    @FXML
    private ComboBox<String> itemsPerPageCombo;

    @FXML
    private Label pageNumberLabel;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    // --------------------------------------------------
    // CATEGORY MANAGEMENT FXML FIELDS
    // --------------------------------------------------

    @FXML
    private TableView<Model> categoryTable;

    @FXML
    private TableColumn<Model, Integer> categoryIdColumn;

    @FXML
    private TableColumn<Model, String> categoryNameColumn;

    @FXML
    private TableColumn<Model, String> categoryDescriptionColumn;

    @FXML
    private TableColumn<Model, String> categoryStatusColumn;

    @FXML
    private TableColumn<Model, Void> categoryActionsColumn;

    @FXML
    private TextField categorySearchField;

    @FXML
    private Label categoryPageNumberLabel;

    @FXML
    private Button previousCategoryPageButton;

    @FXML
    private Button nextCategoryPageButton;

    // --------------------------------------------------
    // PRODUCT POPUP FXML FIELDS
    // --------------------------------------------------

    @FXML
    private TextField productNameField;

    @FXML
    private TextField productCodeField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private ComboBox<String> sizeComboBox;

    @FXML
    private TextField unitPriceField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField reorderLevelField;

    @FXML
    private TextArea descriptionArea;

    // --------------------------------------------------
    // CATEGORY POPUP FXML FIELDS
    // --------------------------------------------------

    @FXML
    private TextField categoryNameField;

    @FXML
    private TextArea categoryDescriptionField;

    @FXML
    private ComboBox<String> categoryStatusCombo;

    // --------------------------------------------------
    // VIEW PRODUCT FXML FIELDS
    // --------------------------------------------------

    @FXML
    private Label productNameLabel;

    @FXML
    private Label productCodeLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label sizeLabel;

    @FXML
    private Label unitPriceLabel;

    @FXML
    private Label quantityLabel;

    @FXML
    private Label reorderLevelLabel;

    @FXML
    private Label descriptionLabel;

    // --------------------------------------------------
    // VIEW CATEGORY FXML FIELDS
    // --------------------------------------------------

    @FXML
    private Label categoryIdLabel;

    @FXML
    private Label categoryDescriptionLabel;

    @FXML
    private Label categoryNameLabel;

    @FXML
    private Label categoryStatusLabel;

    // --------------------------------------------------
    // INITIALIZE
    // --------------------------------------------------

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        try {

            if (inventoryTable != null) {
                setupProductTable();
                loadProducts();
                loadProductSummary();
            }

            if (categoryTable != null) {
                setupCategoryTable();
                loadCategories();
            }

            if (categoryComboBox != null) {
                loadActiveCategories();
            }

            if (sizeComboBox != null) {
                sizeComboBox.setEditable(true);
            }

            if (categoryStatusCombo != null) {
                categoryStatusCombo.setItems(
                    FXCollections.observableArrayList(
                        "Active",
                        "Inactive"
                    )
                );
            }

            if (itemsPerPageCombo != null) {
                itemsPerPageCombo.setItems(
                    FXCollections.observableArrayList(
                        "5", "10", "15", "20"
                    )
                );

                itemsPerPageCombo.setValue("10");
            }

        } catch (Exception e) {
            showError("Initialization Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // PRODUCT TABLE
    // --------------------------------------------------

    private void setupProductTable() {

        productIdColumn.setCellValueFactory(
            new PropertyValueFactory<>("productId")
        );

        productNameColumn.setCellValueFactory(
            new PropertyValueFactory<>("productName")
        );

        categoryColumn.setCellValueFactory(
            new PropertyValueFactory<>("category")
        );

        sizeColumn.setCellValueFactory(
            new PropertyValueFactory<>("size")
        );

        quantityColumn.setCellValueFactory(
            new PropertyValueFactory<>("quantity")
        );

        priceColumn.setCellValueFactory(
            new PropertyValueFactory<>("unitPrice")
        );

        actionsColumn.setCellFactory(column ->
            new TableCell<Model, Void>() {

                private final Button viewButton =
                    new Button("View");

                private final Button editButton =
                    new Button("Edit");

                private final Button deleteButton =
                    new Button("Delete");

                private final HBox buttons =
                    new HBox(6, viewButton, editButton, deleteButton);

                {
                    viewButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        openProductView(model);
                    });

                    editButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        openProductEdit(model);
                    });

                    deleteButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        deleteProduct(model);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);

                    setGraphic(empty ? null : buttons);
                }
            }
        );
    }

    // --------------------------------------------------
    // LOAD PRODUCTS
    // --------------------------------------------------

    private void loadProducts() {

        try {

            displayedProducts = service.getAllProducts();

            int totalPages = Math.max(
                1,
                (int) Math.ceil(
                    (double) displayedProducts.size() / pageSize
                )
            );

            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            displayProductPage();

        } catch (Exception e) {
            showError("Product Loading Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // DISPLAY PRODUCT PAGE
    // --------------------------------------------------

    private void displayProductPage() {

        int totalProducts = displayedProducts.size();

        int totalPages = Math.max(
            1,
            (int) Math.ceil(
                (double) totalProducts / pageSize
            )
        );

        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int fromIndex = (currentPage - 1) * pageSize;

        int toIndex = Math.min(
            fromIndex + pageSize,
            totalProducts
        );

        List<Model> pageProducts =
            displayedProducts.subList(fromIndex, toIndex);

        inventoryTable.setItems(
            FXCollections.observableArrayList(pageProducts)
        );

        pageNumberLabel.setText(
            currentPage + " / " + totalPages
        );

        previousPageButton.setDisable(currentPage <= 1);

        nextPageButton.setDisable(currentPage >= totalPages);
    }

    // --------------------------------------------------
    // PRODUCT PAGINATION
    // --------------------------------------------------

    @FXML
    private void handlePreviousPage() {

        if (currentPage > 1) {
            currentPage--;
            displayProductPage();
        }
    }

    @FXML
    private void handleNextPage() {

        int totalPages = Math.max(
            1,
            (int) Math.ceil(
                (double) displayedProducts.size() / pageSize
            )
        );

        if (currentPage < totalPages) {
            currentPage++;
            displayProductPage();
        }
    }

    @FXML
    private void handleItemsPerPageChange(ActionEvent event) {

        if (itemsPerPageCombo == null
                || itemsPerPageCombo.getValue() == null) {
            return;
        }

        try {

            pageSize = Integer.parseInt(
                itemsPerPageCombo.getValue()
            );

            currentPage = 1;

            displayProductPage();

        } catch (NumberFormatException e) {
            showError(
                "Pagination Error",
                "Select a valid items-per-page value."
            );
        }
    }

    // --------------------------------------------------
    // PRODUCT SUMMARY
    // --------------------------------------------------

    private void loadProductSummary() {

        try {

            totalProductsValue.setText(
                String.valueOf(service.getTotalProducts())
            );

            availableStockValue.setText(
                String.valueOf(service.getAvailableStock())
            );

            lowStockValue.setText(
                String.valueOf(service.getLowStockCount())
            );

            outOfStockValue.setText(
                String.valueOf(service.getOutOfStockCount())
            );

        } catch (Exception e) {
            showError("Summary Loading Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // PRODUCT SEARCH
    // --------------------------------------------------

    @FXML
    private void handleSearch(ActionEvent event) {

        try {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                displayedProducts = service.getAllProducts();
            } else {
                displayedProducts = service.searchProducts(keyword);
            }

            currentPage = 1;

            displayProductPage();

        } catch (Exception e) {
            showError("Search Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // CATEGORY TABLE
    // --------------------------------------------------

    private void setupCategoryTable() {

        categoryIdColumn.setCellValueFactory(
            new PropertyValueFactory<>("categoryId")
        );

        categoryNameColumn.setCellValueFactory(
            new PropertyValueFactory<>("categoryName")
        );

        categoryDescriptionColumn.setCellValueFactory(
            new PropertyValueFactory<>("categoryDescription")
        );

        categoryStatusColumn.setCellValueFactory(
            new PropertyValueFactory<>("categoryStatus")
        );

        categoryActionsColumn.setCellFactory(column ->
            new TableCell<Model, Void>() {

                private final Button viewButton =
                    new Button("View");

                private final Button editButton =
                    new Button("Edit");

                private final Button deleteButton =
                    new Button("Delete");

                private final HBox buttons =
                    new HBox(6, viewButton, editButton, deleteButton);

                {
                    viewButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        openCategoryView(model);
                    });

                    editButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        openCategoryEdit(model);
                    });

                    deleteButton.setOnAction(event -> {
                        Model model = getTableView()
                            .getItems().get(getIndex());

                        deleteCategory(model);
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);

                    setGraphic(empty ? null : buttons);
                }
            }
        );
    }

    // --------------------------------------------------
    // LOAD CATEGORIES
    // --------------------------------------------------

    private void loadCategories() {

        try {

            allCategories = service.getAllCategories();

            categoryCurrentPage = 1;

            displayCategoryPage();

        } catch (Exception e) {
            showError("Category Loading Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // DISPLAY CATEGORY PAGE
    // --------------------------------------------------

    private void displayCategoryPage() {

        int totalPages = Math.max(
            1,
            (int) Math.ceil(
                (double) allCategories.size() / categoryPageSize
            )
        );

        if (categoryCurrentPage > totalPages) {
            categoryCurrentPage = totalPages;
        }

        int start = (categoryCurrentPage - 1) * categoryPageSize;

        int end = Math.min(
            start + categoryPageSize,
            allCategories.size()
        );

        List<Model> pageItems =
            allCategories.subList(start, end);

        categoryTable.setItems(
            FXCollections.observableArrayList(pageItems)
        );

        categoryPageNumberLabel.setText(
            categoryCurrentPage + " / " + totalPages
        );

        previousCategoryPageButton.setDisable(
            categoryCurrentPage <= 1
        );

        nextCategoryPageButton.setDisable(
            categoryCurrentPage >= totalPages
        );
    }

    // --------------------------------------------------
    // CATEGORY SEARCH
    // --------------------------------------------------

    @FXML
    private void handleSearchCategory(ActionEvent event) {

        try {

            String keyword = categorySearchField.getText().trim();

            if (keyword.isEmpty()) {
                loadCategories();
                return;
            }

            allCategories = service.searchCategories(keyword);

            categoryCurrentPage = 1;

            displayCategoryPage();

        } catch (Exception e) {
            showError("Category Search Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // CATEGORY PAGINATION
    // --------------------------------------------------

    @FXML
    private void handlePreviousCategoryPage(ActionEvent event) {

        if (categoryCurrentPage > 1) {
            categoryCurrentPage--;
            displayCategoryPage();
        }
    }

    @FXML
    private void handleNextCategoryPage(ActionEvent event) {

        int totalPages = Math.max(
            1,
            (int) Math.ceil(
                (double) allCategories.size() / categoryPageSize
            )
        );

        if (categoryCurrentPage < totalPages) {
            categoryCurrentPage++;
            displayCategoryPage();
        }
    }

    // --------------------------------------------------
    // LOAD ACTIVE CATEGORIES
    // --------------------------------------------------

    private void loadActiveCategories() {

        try {

            List<String> categories =
                service.getActiveCategoryNames();

            categoryComboBox.setItems(
                FXCollections.observableArrayList(categories)
            );

        } catch (Exception e) {
            showError("Category Loading Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // ADD PRODUCT POPUP
    // --------------------------------------------------

    @FXML
    private void handleAddProduct(ActionEvent event) {

        openPopup(
            event,
            "/Inventory/AddProduct.fxml",
            "Add Product",
            null,
            null
        );
    }

    // --------------------------------------------------
    // EDIT PRODUCT POPUP
    // --------------------------------------------------

    private void openProductEdit(Model model) {

        openPopup(
            null,
            "/Inventory/EditProduct.fxml",
            "Edit Product",
            model,
            null
        );
    }

    // --------------------------------------------------
    // VIEW PRODUCT POPUP
    // --------------------------------------------------

    private void openProductView(Model model) {

        openPopup(
            null,
            "/Inventory/ViewProduct.fxml",
            "Product Details",
            model,
            null
        );
    }

    // --------------------------------------------------
    // ADD CATEGORY POPUP
    // --------------------------------------------------

    @FXML
    private void handleAddCategory(ActionEvent event) {

        openPopup(
            event,
            "/Inventory/AddCategory.fxml",
            "Add Category",
            null,
            null
        );
    }

    // --------------------------------------------------
    // EDIT CATEGORY POPUP
    // --------------------------------------------------

    private void openCategoryEdit(Model model) {

        openPopup(
            null,
            "/Inventory/EditCategory.fxml",
            "Edit Category",
            null,
            model
        );
    }

    // --------------------------------------------------
    // VIEW CATEGORY POPUP
    // --------------------------------------------------

    private void openCategoryView(Model model) {

        openPopup(
            null,
            "/Inventory/ViewCategory.fxml",
            "Category Details",
            null,
            model
        );
    }

    // --------------------------------------------------
    // COMMON POPUP LOADER
    // --------------------------------------------------

    private void openPopup(
            ActionEvent event,
            String path,
            String title,
            Model product,
            Model category) {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(path)
            );

            Parent root = loader.load();

            InventoryController popupController =
                loader.getController();

            popupController.parentController = this;

            if (product != null) {

                if (path.contains("EditProduct")) {
                    popupController.setProductForEdit(product);
                } else {
                    popupController.setProductForView(product);
                }
            }

            if (category != null) {

                if (path.contains("EditCategory")) {
                    popupController.setCategoryForEdit(category);
                } else {
                    popupController.setCategoryForView(category);
                }
            }

            Stage owner;

            if (event != null) {
                owner = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();
            } else {
                owner = (Stage) getCurrentTable()
                    .getScene().getWindow();
            }

            Stage popup = new Stage();

            popup.initOwner(owner);
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle(title);
            popup.setScene(new Scene(root));
            popup.setResizable(false);
            popup.showAndWait();

        } catch (Exception e) {
            showError("Popup Error", e.getMessage());
        }
    }

    private Node getCurrentTable() {

        if (inventoryTable != null) {
            return inventoryTable;
        }

        return categoryTable;
    }

    // --------------------------------------------------
    // SET PRODUCT DATA FOR EDIT
    // --------------------------------------------------

    private void setProductForEdit(Model model) {

        selectedProduct = model;

        productNameField.setText(model.getProductName());

        productCodeField.setText(
            String.valueOf(model.getProductId())
        );

        categoryComboBox.setValue(model.getCategory());

        sizeComboBox.setValue(model.getSize());

        unitPriceField.setText(
            model.getUnitPrice().toString()
        );

        quantityField.setText(
            String.valueOf(model.getQuantity())
        );

        reorderLevelField.setText(
            String.valueOf(model.getReorderLevel())
        );

        descriptionArea.setText(model.getDescription());
    }

    // --------------------------------------------------
    // SET PRODUCT DATA FOR VIEW
    // --------------------------------------------------

    private void setProductForView(Model model) {

        productNameLabel.setText(model.getProductName());

        productCodeLabel.setText(
            String.valueOf(model.getProductId())
        );

        categoryLabel.setText(model.getCategory());

        sizeLabel.setText(
            model.getSize() == null ? "--" : model.getSize()
        );

        unitPriceLabel.setText(
            "₹ " + model.getUnitPrice()
        );

        quantityLabel.setText(
            String.valueOf(model.getQuantity())
        );

        reorderLevelLabel.setText(
            String.valueOf(model.getReorderLevel())
        );

        descriptionLabel.setText(
            model.getDescription() == null
                || model.getDescription().trim().isEmpty()
                ? "No description available"
                : model.getDescription()
        );
    }

    // --------------------------------------------------
    // SAVE PRODUCT
    // --------------------------------------------------

    @FXML
    private void handleSaveProduct(ActionEvent event) {

        try {

            Model model = readProductForm();

            service.addProduct(model);

            showInformation(
                "Success",
                "Product added successfully."
            );

            closePopup();

            if (parentController != null) {
                parentController.refreshProducts();
            }

        } catch (Exception e) {
            showError("Product Save Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // UPDATE PRODUCT
    // --------------------------------------------------

    @FXML
    private void handleUpdateProduct(ActionEvent event) {

        try {

            if (selectedProduct == null) {
                throw new IllegalArgumentException(
                    "Product details are not available."
                );
            }

            Model model = readProductForm();

            model.setProductId(selectedProduct.getProductId());

            service.updateProduct(model);

            showInformation(
                "Success",
                "Product updated successfully."
            );

            closePopup();

            if (parentController != null) {
                parentController.refreshProducts();
            }

        } catch (Exception e) {
            showError("Product Update Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // READ PRODUCT FORM
    // --------------------------------------------------

    private Model readProductForm() {

        String name = productNameField.getText().trim();

        String category = categoryComboBox.getValue();

        String size = sizeComboBox.getEditor().getText().trim();

        String priceText = unitPriceField.getText().trim();

        String quantityText = quantityField.getText().trim();

        String reorderText = reorderLevelField.getText().trim();

        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Enter product name."
            );
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Select a category."
            );
        }

        if (priceText.isEmpty()
                || quantityText.isEmpty()
                || reorderText.isEmpty()) {

            throw new IllegalArgumentException(
                "Enter price, quantity and reorder level."
            );
        }

        BigDecimal price = new BigDecimal(priceText);

        int quantity = Integer.parseInt(quantityText);

        int reorderLevel = Integer.parseInt(reorderText);

        return new Model(
            0,
            name,
            category,
            size.isEmpty() ? null : size,
            quantity,
            price,
            reorderLevel,
            description
        );
    }

    // --------------------------------------------------
    // DELETE PRODUCT
    // --------------------------------------------------

    private void deleteProduct(Model model) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Product");
        alert.setHeaderText("Delete " + model.getProductName() + "?");
        alert.setContentText(
            "Are you sure you want to delete this product?"
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                service.deleteProduct(model.getProductId());

                showInformation(
                    "Success",
                    "Product deleted successfully."
                );

                refreshProducts();

            } catch (Exception e) {
                showError("Delete Error", e.getMessage());
            }
        }
    }

    // --------------------------------------------------
    // SET CATEGORY DATA FOR EDIT
    // --------------------------------------------------

    private void setCategoryForEdit(Model model) {

        selectedCategory = model;

        categoryNameField.setText(model.getCategoryName());

        categoryDescriptionField.setText(
            model.getCategoryDescription()
        );

        categoryStatusCombo.setValue(model.getCategoryStatus());
    }

    // --------------------------------------------------
    // SET CATEGORY DATA FOR VIEW
    // --------------------------------------------------

    private void setCategoryForView(Model model) {

        categoryIdLabel.setText(
            String.valueOf(model.getCategoryId())
        );

        categoryNameLabel.setText(model.getCategoryName());

        categoryDescriptionLabel.setText(
            model.getCategoryDescription() == null
                || model.getCategoryDescription().trim().isEmpty()
                ? "--"
                : model.getCategoryDescription()
        );

        categoryStatusLabel.setText(model.getCategoryStatus());
    }

    // --------------------------------------------------
    // SAVE CATEGORY
    // --------------------------------------------------

    @FXML
    private void handleSaveCategory(ActionEvent event) {

        try {

            Model model = readCategoryForm();

            service.addCategory(model);

            showInformation(
                "Success",
                "Category added successfully."
            );

            closePopup();

            if (parentController != null) {
                parentController.refreshCategories();
            }

        } catch (Exception e) {
            showError("Category Save Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // UPDATE CATEGORY
    // --------------------------------------------------

    @FXML
    private void handleUpdateCategory(ActionEvent event) {

        try {

            if (selectedCategory == null) {
                throw new IllegalArgumentException(
                    "Category details are not available."
                );
            }

            Model model = readCategoryForm();

            model.setCategoryId(
                selectedCategory.getCategoryId()
            );

            service.updateCategory(model);

            showInformation(
                "Success",
                "Category updated successfully."
            );

            closePopup();

            if (parentController != null) {
                parentController.refreshCategories();
            }

        } catch (Exception e) {
            showError("Category Update Error", e.getMessage());
        }
    }

    // --------------------------------------------------
    // READ CATEGORY FORM
    // --------------------------------------------------

    private Model readCategoryForm() {

        String name = categoryNameField.getText().trim();

        String description =
            categoryDescriptionField.getText().trim();

        String status = categoryStatusCombo.getValue();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Enter category name."
            );
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Select category status."
            );
        }

        Model model = new Model();

        model.setCategoryName(name);
        model.setCategoryDescription(description);
        model.setCategoryStatus(status);

        return model;
    }

    // --------------------------------------------------
    // DELETE CATEGORY
    // --------------------------------------------------

    private void deleteCategory(Model model) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Category");

        alert.setHeaderText(
            "Delete " + model.getCategoryName() + "?"
        );

        alert.setContentText(
            "Are you sure you want to delete this category?"
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                service.deleteCategory(model.getCategoryId());

                showInformation(
                    "Success",
                    "Category deleted successfully."
                );

                refreshCategories();

            } catch (Exception e) {
                showError("Category Delete Error", e.getMessage());
            }
        }
    }

    // --------------------------------------------------
    // REFRESH DATA
    // --------------------------------------------------

    private void refreshProducts() {

        loadProducts();
        loadProductSummary();
    }

    private void refreshCategories() {

        loadCategories();
    }

    // --------------------------------------------------
    // CLOSE POPUPS
    // --------------------------------------------------

    @FXML
    private void handleCancelProduct(ActionEvent event) {
        closePopup();
    }

    @FXML
    private void handleCancelCategory(ActionEvent event) {
        closePopup();
    }

    @FXML
    private void handleClosePopup(ActionEvent event) {
        closePopup();
    }

    private void closePopup() {

        if (productNameField != null) {
            closeWindow(productNameField);
        } else if (categoryNameField != null) {
            closeWindow(categoryNameField);
        } else if (closeProductButtonExists()) {
            closeWindow(productNameLabel);
        } else if (categoryIdLabel != null) {
            closeWindow(categoryIdLabel);
        }
    }

    private boolean closeProductButtonExists() {
        return productNameLabel != null;
    }

    private void closeWindow(Node node) {

        if (node != null && node.getScene() != null) {

            Stage stage = (Stage) node.getScene().getWindow();

            stage.close();
        }
    }

    // --------------------------------------------------
    // INVENTORY / CATEGORY NAVIGATION
    // --------------------------------------------------

    @FXML
    private void handleOpenCategories(ActionEvent event)
            throws IOException {

        navigate(
            event,
            "/Inventory/category.fxml",
            "Category Management"
        );
    }

    @FXML
    private void handleBackToInventory(ActionEvent event)
            throws IOException {

        navigate(
            event,
            "/Inventory/Inventory.fxml",
            "Inventory"
        );
    }

    // --------------------------------------------------
    // SIDEBAR NAVIGATION
    // --------------------------------------------------

    @FXML
    private void handleDashboard(ActionEvent event)
            throws IOException {

        navigate(event, "/Dashboard/dash.fxml", "Dashboard");
    }

    @FXML
    private void handleCustomers(ActionEvent event)
            throws IOException {

        navigate(event, "/Customer/customer.fxml", "Customers");
    }

    @FXML
    private void handleMeasurements(ActionEvent event)
            throws IOException {

        navigate(event, "/Measurements/measurements.fxml", "Measurements");
    }

    @FXML
    private void handleTailoring(ActionEvent event)
            throws IOException {

        navigate(event, "/Tailoring/tailoring.fxml", "Tailoring");
    }

    @FXML
    private void handleOrders(ActionEvent event)
            throws IOException {

        navigate(event, "/Orders/orders.fxml", "Orders");
    }

    @FXML
    private void handleBilling(ActionEvent event)
            throws IOException {

        navigate(event, "/Billing/billing.fxml", "Billing");
    }

    @FXML
    private void handleReports(ActionEvent event)
            throws IOException {

        navigate(event, "/Reports/reports.fxml", "Reports");
    }

    @FXML
    private void handleSettings(ActionEvent event)
            throws IOException {

        navigate(event, "/Settings/settings.fxml", "Settings");
    }

    @FXML
    private void handleLogout(ActionEvent event)
            throws IOException {

        navigate(event, "/botique/FXMLDocument.fxml", "Login");
    }

    // --------------------------------------------------
    // COMMON NAVIGATION
    // --------------------------------------------------

    private void navigate(
            ActionEvent event,
            String path,
            String title) throws IOException {

        Parent root = FXMLLoader.load(
            getClass().getResource(path)
        );

        Stage stage = (Stage) ((Node) event.getSource())
            .getScene().getWindow();

        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();
    }

    // --------------------------------------------------
    // ALERTS
    // --------------------------------------------------

    private void showInformation(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);

        alert.setContentText(
            message == null || message.trim().isEmpty()
                ? "An unexpected error occurred."
                : message
        );

        alert.showAndWait();
    }
}