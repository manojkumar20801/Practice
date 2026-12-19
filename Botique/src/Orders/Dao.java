
package Orders;

import Database.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Dao {

    // MAP RESULT TO ORDER MODEL
    private Model mapOrder(ResultSet rs) throws SQLException {

        Model m = new Model();

        m.setOrderId(rs.getInt("order_id"));
        m.setCustomerId(rs.getInt("customer_id"));
        m.setCustomerName(rs.getString("customer_name"));

        if (rs.getDate("order_date") != null) {
            m.setOrderDate(rs.getDate("order_date").toLocalDate());
        }

        if (rs.getDate("delivery_date") != null) {
            m.setDeliveryDate(rs.getDate("delivery_date").toLocalDate());
        }

        m.setOrderCategory(rs.getString("order_category"));
        m.setOrderType(rs.getString("order_type"));
        m.setOrderStatus(rs.getString("order_status"));
        m.setAdvanceAmount(rs.getBigDecimal("advance_amount"));
        m.setTotalAmount(rs.getBigDecimal("total_amount"));
        m.setOrderDescription(rs.getString("order_description"));

        return m;
    }

    // VIEW ORDERS
    public ObservableList<Model> view()
            throws ClassNotFoundException, SQLException {

        ObservableList<Model> list =
                FXCollections.observableArrayList();

        String sql = "SELECT o.*, c.customer_name "
                + "FROM orders o "
                + "JOIN customers c "
                + "ON o.customer_id = c.customer_id "
                + "ORDER BY o.order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapOrder(rs));
            }
        }

        return list;
    }

    // INSERT ORDER + ORDER ITEMS + STOCK DEDUCTION
    public int insert(Model m)
            throws ClassNotFoundException, SQLException {

        String sql = "INSERT INTO orders "
                + "(customer_id, order_date, delivery_date, "
                + "order_category, order_type, order_status, "
                + "advance_amount, total_amount, order_description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int orderId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, m.getCustomerId());
                    ps.setDate(2, java.sql.Date.valueOf(m.getOrderDate()));
                    ps.setDate(3, java.sql.Date.valueOf(m.getDeliveryDate()));
                    ps.setString(4, m.getOrderCategory());
                    ps.setString(5, m.getOrderType());
                    ps.setString(6, m.getOrderStatus());
                    ps.setBigDecimal(7, m.getAdvanceAmount());
                    ps.setBigDecimal(8, m.getTotalAmount());
                    ps.setString(9, m.getOrderDescription());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Order could not be saved.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Order ID was not generated.");
                        }

                        orderId = keys.getInt(1);
                    }
                }

                List<Model> items = m.getOrderItems();

                if ("Product Sale".equals(m.getOrderCategory())
                        && (items == null || items.isEmpty())) {
                    throw new SQLException(
                            "Product Sale must contain at least one product.");
                }

                if (items != null && !items.isEmpty()) {

                    BigDecimal itemsTotal = BigDecimal.ZERO;

                    for (Model item : items) {

                        validateOrderItem(item);

                        BigDecimal lineTotal = item.getUnitPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));

                        itemsTotal = itemsTotal.add(lineTotal);

                        insertOrderItem(con, orderId, item, lineTotal);

                        if (!"Cancelled".equals(m.getOrderStatus())) {
                            deductStock(con, item.getProductId(),
                                    item.getQuantity());
                        }
                    }

                    if ("Product Sale".equals(m.getOrderCategory())
                            && itemsTotal.compareTo(m.getTotalAmount()) != 0) {
                        throw new SQLException(
                                "Product Sale total does not match product items total.");
                    }
                }

                con.commit();
                return 1;

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // VALIDATE ORDER ITEM
    private void validateOrderItem(Model item) throws SQLException {

        if (item == null
                || item.getProductId() <= 0
                || item.getQuantity() <= 0
                || item.getUnitPrice() == null
                || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new SQLException("Invalid order item details.");
        }
    }

    // INSERT ORDER ITEM
    private void insertOrderItem(
            Connection con,
            int orderId,
            Model item,
            BigDecimal lineTotal) throws SQLException {

        String sql = "INSERT INTO order_items "
                + "(order_id, product_id, quantity, unit_price, line_total) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            ps.setBigDecimal(5, lineTotal);

            ps.executeUpdate();
        }
    }

    // DEDUCT STOCK SAFELY
    private void deductStock(
            Connection con,
            int productId,
            int quantity) throws SQLException {

        String sql = "UPDATE inventory_products "
                + "SET quantity = quantity - ? "
                + "WHERE product_id = ? AND quantity >= ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Insufficient stock or product not found. Product ID: "
                                + productId);
            }
        }
    }

    // RESTORE STOCK
    private void restoreOrderStock(
            Connection con,
            int orderId) throws SQLException {

        String selectSql = "SELECT product_id, quantity "
                + "FROM order_items WHERE order_id = ?";

        String updateSql = "UPDATE inventory_products "
                + "SET quantity = quantity + ? "
                + "WHERE product_id = ?";

        try (PreparedStatement selectPs = con.prepareStatement(selectSql);
             PreparedStatement updatePs = con.prepareStatement(updateSql)) {

            selectPs.setInt(1, orderId);

            try (ResultSet rs = selectPs.executeQuery()) {

                while (rs.next()) {

                    int productId = rs.getInt("product_id");
                    int quantity = rs.getInt("quantity");

                    updatePs.setInt(1, quantity);
                    updatePs.setInt(2, productId);

                    if (updatePs.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to restore stock for product ID: "
                                        + productId);
                    }
                }
            }
        }
    }

    // GET CURRENT ORDER STATUS AND LOCK THE ROW
    private String getOrderStatusForUpdate(
            Connection con,
            int orderId) throws SQLException {

        String sql = "SELECT order_status FROM orders "
                + "WHERE order_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return rs.getString("order_status");
            }
        }
    }

    // DEDUCT EXISTING ORDER ITEMS AGAIN
    private void deductExistingOrderStock(
            Connection con,
            int orderId) throws SQLException {

        String sql = "SELECT product_id, quantity "
                + "FROM order_items WHERE order_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    deductStock(
                            con,
                            rs.getInt("product_id"),
                            rs.getInt("quantity"));
                }
            }
        }
    }

    // UPDATE ORDER
    public int update(Model m)
            throws ClassNotFoundException, SQLException {

        String sql = "UPDATE orders SET "
                + "customer_id = ?, "
                + "order_date = ?, "
                + "delivery_date = ?, "
                + "order_category = ?, "
                + "order_type = ?, "
                + "order_status = ?, "
                + "advance_amount = ?, "
                + "total_amount = ?, "
                + "order_description = ? "
                + "WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String oldStatus =
                        getOrderStatusForUpdate(con, m.getOrderId());

                if (oldStatus == null) {
                    con.rollback();
                    return 0;
                }

                boolean wasCancelled = "Cancelled".equals(oldStatus);
                boolean isCancelled =
                        "Cancelled".equals(m.getOrderStatus());

                // Cancelled -> Active: deduct stock again.
                if (wasCancelled && !isCancelled) {
                    deductExistingOrderStock(con, m.getOrderId());
                }

                // Active -> Cancelled: restore stock once.
                if (!wasCancelled && isCancelled) {
                    restoreOrderStock(con, m.getOrderId());
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, m.getCustomerId());
                    ps.setDate(2, java.sql.Date.valueOf(m.getOrderDate()));
                    ps.setDate(3, java.sql.Date.valueOf(m.getDeliveryDate()));
                    ps.setString(4, m.getOrderCategory());
                    ps.setString(5, m.getOrderType());
                    ps.setString(6, m.getOrderStatus());
                    ps.setBigDecimal(7, m.getAdvanceAmount());
                    ps.setBigDecimal(8, m.getTotalAmount());
                    ps.setString(9, m.getOrderDescription());
                    ps.setInt(10, m.getOrderId());

                    int result = ps.executeUpdate();

                    if (result == 0) {
                        throw new SQLException("Order update failed.");
                    }
                }

                con.commit();
                return 1;

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // DELETE ORDER + RESTORE STOCK
    public int delete(int orderId)
            throws ClassNotFoundException, SQLException {

        String sql = "DELETE FROM orders WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String oldStatus =
                        getOrderStatusForUpdate(con, orderId);

                if (oldStatus == null) {
                    con.rollback();
                    return 0;
                }

                // Restore only if stock was previously deducted.
                if (!"Cancelled".equals(oldStatus)) {
                    restoreOrderStock(con, orderId);
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, orderId);

                    int result = ps.executeUpdate();

                    if (result == 0) {
                        throw new SQLException("Order deletion failed.");
                    }
                }

                con.commit();
                return 1;

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // SEARCH ORDERS
    public ObservableList<Model> search(String keyword)
            throws ClassNotFoundException, SQLException {

        ObservableList<Model> list =
                FXCollections.observableArrayList();

        String sql = "SELECT o.*, c.customer_name "
                + "FROM orders o "
                + "JOIN customers c "
                + "ON o.customer_id = c.customer_id "
                + "WHERE CAST(o.order_id AS TEXT) ILIKE ? "
                + "OR c.customer_name ILIKE ? "
                + "OR o.order_category ILIKE ? "
                + "OR o.order_type ILIKE ? "
                + "OR o.order_status ILIKE ? "
                + "ORDER BY o.order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String searchValue = "%" + keyword + "%";

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);
            ps.setString(4, searchValue);
            ps.setString(5, searchValue);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        }

        return list;
    }
    // GET ORDER ITEMS FOR VIEW POPUP
public ObservableList<Model> getOrderItems(int orderId)
        throws ClassNotFoundException, SQLException {

    ObservableList<Model> items =
            javafx.collections.FXCollections.observableArrayList();

    String sql = "SELECT oi.product_id, oi.quantity, "
            + "oi.unit_price, oi.line_total, "
            + "ip.product_name, ip.category, ip.size, "
            + "ip.quantity AS available_stock "
            + "FROM order_items oi "
            + "JOIN inventory_products ip "
            + "ON oi.product_id = ip.product_id "
            + "WHERE oi.order_id = ? "
            + "ORDER BY oi.order_item_id";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, orderId);

        try (ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Model item = new Model();

                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setCategory(rs.getString("category"));
                item.setSize(rs.getString("size"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getBigDecimal("unit_price"));
                item.setLineTotal(rs.getBigDecimal("line_total"));
                item.setAvailableStock(
                        rs.getInt("available_stock"));

                items.add(item);
            }
        }
    }

    return items;
}
}
