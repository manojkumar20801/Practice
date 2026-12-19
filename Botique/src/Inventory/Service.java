
package Inventory;

import java.sql.SQLException;
import java.util.List;

public class Service {

    private final Dao dao = new Dao();

    // ================= PRODUCT OPERATIONS =================

    public void addProduct(Model model)
            throws SQLException, ClassNotFoundException {

        validateProduct(model);
        dao.addProduct(model);
    }

    public void updateProduct(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null || model.getProductId() <= 0) {
            throw new IllegalArgumentException("Valid product details are required.");
        }

        validateProduct(model);
        dao.updateProduct(model);
    }

    public void deleteProduct(int productId)
            throws SQLException, ClassNotFoundException {

        if (productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }

        dao.deleteProduct(productId);
    }

    public List<Model> getAllProducts()
            throws SQLException, ClassNotFoundException {

        return dao.getAllProducts();
    }

    public List<Model> searchProducts(String keyword)
            throws SQLException, ClassNotFoundException {

        return dao.searchProducts(keyword);
    }

    private void validateProduct(Model model) {

        if (model == null) {
            throw new IllegalArgumentException("Product details cannot be empty.");
        }

        if (isEmpty(model.getProductName())) {
            throw new IllegalArgumentException("Product name is required.");
        }

        if (isEmpty(model.getCategory())) {
            throw new IllegalArgumentException("Select a product category.");
        }

        if (model.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        if (model.getReorderLevel() < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }

        if (model.getUnitPrice() == null
                || model.getUnitPrice().signum() < 0) {

            throw new IllegalArgumentException("Enter a valid unit price.");
        }
    }

    // ================= PRODUCT SUMMARY =================

    public int getTotalProducts()
            throws SQLException, ClassNotFoundException {

        return dao.getTotalProducts();
    }

    public int getAvailableStock()
            throws SQLException, ClassNotFoundException {

        return dao.getAvailableStock();
    }

    public int getLowStockCount()
            throws SQLException, ClassNotFoundException {

        return dao.getLowStockCount();
    }

    public int getOutOfStockCount()
            throws SQLException, ClassNotFoundException {

        return dao.getOutOfStockCount();
    }

    // ================= CATEGORY OPERATIONS =================

    public void addCategory(Model model)
            throws SQLException, ClassNotFoundException {

        validateCategory(model);
        dao.addCategory(model);
    }

    public void updateCategory(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null || model.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Valid category details are required.");
        }

        validateCategory(model);
        dao.updateCategory(model);
    }

    public void deleteCategory(int categoryId)
            throws SQLException, ClassNotFoundException {

        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        dao.deleteCategory(categoryId);
    }

    public List<Model> getAllCategories()
            throws SQLException, ClassNotFoundException {

        return dao.getAllCategories();
    }

    public List<Model> searchCategories(String keyword)
            throws SQLException, ClassNotFoundException {

        return dao.searchCategories(keyword);
    }

    public List<String> getActiveCategoryNames()
            throws SQLException, ClassNotFoundException {

        return dao.getActiveCategoryNames();
    }

    private void validateCategory(Model model) {

        if (model == null) {
            throw new IllegalArgumentException("Category details cannot be empty.");
        }

        if (isEmpty(model.getCategoryName())) {
            throw new IllegalArgumentException("Category name is required.");
        }

        if (isEmpty(model.getCategoryStatus())) {
            throw new IllegalArgumentException("Select category status.");
        }

        if (!model.getCategoryStatus().equals("Active")
                && !model.getCategoryStatus().equals("Inactive")) {

            throw new IllegalArgumentException("Invalid category status.");
        }
    }

    // ================= COMMON VALIDATION =================

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
