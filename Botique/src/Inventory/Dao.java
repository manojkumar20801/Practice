
package Inventory;

import Database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    // ================= PRODUCT OPERATIONS =================

    public void addProduct(Model model)
            throws SQLException, ClassNotFoundException {

        String sql = "INSERT INTO inventory_products "
                + "(product_name, category, size, quantity, unit_price, "
                + "reorder_level, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, model.getProductName());
            ps.setString(2, model.getCategory());
            ps.setString(3, model.getSize());
            ps.setInt(4, model.getQuantity());
            ps.setBigDecimal(5, model.getUnitPrice());
            ps.setInt(6, model.getReorderLevel());
            ps.setString(7, model.getDescription());

            ps.executeUpdate();
        }
    }

    public void updateProduct(Model model)
            throws SQLException, ClassNotFoundException {

        String sql = "UPDATE inventory_products SET "
                + "product_name = ?, category = ?, size = ?, "
                + "quantity = ?, unit_price = ?, reorder_level = ?, "
                + "description = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, model.getProductName());
            ps.setString(2, model.getCategory());
            ps.setString(3, model.getSize());
            ps.setInt(4, model.getQuantity());
            ps.setBigDecimal(5, model.getUnitPrice());
            ps.setInt(6, model.getReorderLevel());
            ps.setString(7, model.getDescription());
            ps.setInt(8, model.getProductId());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product not found.");
            }
        }
    }

    public void deleteProduct(int productId)
            throws SQLException, ClassNotFoundException {

        String sql = "DELETE FROM inventory_products "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product not found.");
            }
        }
    }

    public List<Model> getAllProducts()
            throws SQLException, ClassNotFoundException {

        List<Model> products = new ArrayList<>();

//        String sql = "SELECT * FROM inventory_products "
//                + "ORDER BY product_id DESC";

           String sql = "SELECT * FROM inventory_products "
           + "WHERE category = 'saree' ";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    public List<Model> searchProducts(String keyword)
            throws SQLException, ClassNotFoundException {

        List<Model> products = new ArrayList<>();

        String sql = "SELECT * FROM inventory_products "
                + "WHERE product_name ILIKE ? "
                + "OR CAST(product_id AS TEXT) ILIKE ? "
                + "OR category ILIKE ? "
                + "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String value = "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        }

        return products;
    }

    private Model mapProduct(ResultSet rs) throws SQLException {

        Model model = new Model();

        model.setProductId(rs.getInt("product_id"));
        model.setProductName(rs.getString("product_name"));
        model.setCategory(rs.getString("category"));
        model.setSize(rs.getString("size"));
        model.setQuantity(rs.getInt("quantity"));
        model.setUnitPrice(rs.getBigDecimal("unit_price"));
        model.setReorderLevel(rs.getInt("reorder_level"));
        model.setDescription(rs.getString("description"));

        return model;
    }

    // ================= PRODUCT SUMMARY =================

    public int getTotalProducts()
            throws SQLException, ClassNotFoundException {

        return getCount(
                "SELECT COUNT(*) FROM inventory_products"
        );
    }

    public int getAvailableStock()
            throws SQLException, ClassNotFoundException {

        return getCount(
                "SELECT COALESCE(SUM(quantity), 0) "
                + "FROM inventory_products WHERE quantity > 0"
        );
    }

    public int getLowStockCount()
            throws SQLException, ClassNotFoundException {

        return getCount(
                "SELECT COUNT(*) FROM inventory_products "
                + "WHERE quantity > 0 AND quantity <= reorder_level"
        );
    }

    public int getOutOfStockCount()
            throws SQLException, ClassNotFoundException {

        return getCount(
                "SELECT COUNT(*) FROM inventory_products "
                + "WHERE quantity = 0"
        );
    }

    private int getCount(String sql)
            throws SQLException, ClassNotFoundException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // ================= CATEGORY OPERATIONS =================

    public void addCategory(Model model)
            throws SQLException, ClassNotFoundException {

        String sql = "INSERT INTO inventory_categories "
                + "(category_name, description, status) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, model.getCategoryName().trim());
            ps.setString(2, model.getCategoryDescription());
            ps.setString(3, model.getCategoryStatus());

            ps.executeUpdate();
        }
    }

    public void updateCategory(Model model)
            throws SQLException, ClassNotFoundException {

        String selectSql =
                "SELECT category_name FROM inventory_categories "
                + "WHERE category_id = ?";

        String updateCategorySql =
                "UPDATE inventory_categories SET "
                + "category_name = ?, description = ?, status = ? "
                + "WHERE category_id = ?";

        String updateProductsSql =
                "UPDATE inventory_products "
                + "SET category = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE category = ?";

        try (Connection con = DBConnection.getConnection()) {

            boolean originalAutoCommit = con.getAutoCommit();

            try {

                con.setAutoCommit(false);

                String oldName;

                try (PreparedStatement ps =
                        con.prepareStatement(selectSql)) {

                    ps.setInt(1, model.getCategoryId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Category not found.");
                        }

                        oldName = rs.getString("category_name");
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(updateCategorySql)) {

                    ps.setString(1, model.getCategoryName().trim());
                    ps.setString(2, model.getCategoryDescription());
                    ps.setString(3, model.getCategoryStatus());
                    ps.setInt(4, model.getCategoryId());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Category update failed.");
                    }
                }

                // Update existing products when category name changes.
                try (PreparedStatement ps =
                        con.prepareStatement(updateProductsSql)) {

                    ps.setString(1, model.getCategoryName().trim());
                    ps.setString(2, oldName);

                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    public void deleteCategory(int categoryId)
            throws SQLException, ClassNotFoundException {

        String checkSql =
                "SELECT category_name FROM inventory_categories "
                + "WHERE category_id = ?";

        String productCheckSql =
                "SELECT COUNT(*) FROM inventory_products "
                + "WHERE category = ?";

        String deleteSql =
                "DELETE FROM inventory_categories "
                + "WHERE category_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            String categoryName;

            try (PreparedStatement ps =
                    con.prepareStatement(checkSql)) {

                ps.setInt(1, categoryId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Category not found.");
                    }

                    categoryName = rs.getString("category_name");
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(productCheckSql)) {

                ps.setString(1, categoryName);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        throw new SQLException(
                                "This category is used by existing products. "
                                + "You cannot delete it."
                        );
                    }
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(deleteSql)) {

                ps.setInt(1, categoryId);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    throw new SQLException("Category not found.");
                }
            }
        }
    }

    public List<Model> getAllCategories()
            throws SQLException, ClassNotFoundException {

        List<Model> categories = new ArrayList<>();

        String sql = "SELECT * FROM inventory_categories "
                + "ORDER BY category_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }
        }

        return categories;
    }

    public List<Model> searchCategories(String keyword)
            throws SQLException, ClassNotFoundException {

        List<Model> categories = new ArrayList<>();

        String sql = "SELECT * FROM inventory_categories "
                + "WHERE category_name ILIKE ? "
                + "OR CAST(category_id AS TEXT) ILIKE ? "
                + "OR status ILIKE ? "
                + "ORDER BY category_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String value = "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";

            ps.setString(1, value);
            ps.setString(2, value);
            ps.setString(3, value);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    categories.add(mapCategory(rs));
                }
            }
        }

        return categories;
    }

    public List<String> getActiveCategoryNames()
            throws SQLException, ClassNotFoundException {

        List<String> names = new ArrayList<>();

        String sql = "SELECT category_name "
                + "FROM inventory_categories "
                + "WHERE status = 'Active' "
                + "ORDER BY category_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString("category_name"));
            }
        }

        return names;
    }

    private Model mapCategory(ResultSet rs) throws SQLException {

        Model model = new Model();

        model.setCategoryId(rs.getInt("category_id"));
        model.setCategoryName(rs.getString("category_name"));
        model.setCategoryDescription(rs.getString("description"));
        model.setCategoryStatus(rs.getString("status"));

        return model;
    }
}
