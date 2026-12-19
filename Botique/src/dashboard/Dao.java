package dashboard;

import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    // Dashboard Summary
    public Model getDashboardSummary() {

        Model model = new Model();

        String customerSQL =
                "SELECT COUNT(*) FROM customers";

        String orderSQL =
                "SELECT COUNT(*) FROM orders";

        String pendingSQL =
                "SELECT COUNT(*) FROM orders WHERE order_status = 'Pending'";

        String salesSQL =
                "SELECT COALESCE(SUM(payment_amount), 0) "
                + "FROM invoice_payments "
                + "WHERE payment_date >= DATE_TRUNC('month', CURRENT_DATE) "
                + "AND payment_date < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'";

        String stockSQL =
                "SELECT COUNT(*) FROM inventory_products "
                + "WHERE quantity <= reorder_level";

        try (Connection con = DBConnection.getConnection()) {

            model.setTotalCustomers(getCount(con, customerSQL));
            model.setTotalOrders(getCount(con, orderSQL));
            model.setPendingOrders(getCount(con, pendingSQL));
            model.setMonthlySales(getAmount(con, salesSQL));
            model.setLowStockCount(getCount(con, stockSQL));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return model;
    }

    // Count Query
    private int getCount(Connection con, String sql)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Amount Query
    private double getAmount(Connection con, String sql)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        }

        return 0.0;
    }

    // Recent Orders
    public List<Model> getRecentOrders() {

        List<Model> list = new ArrayList<>();

        String sql =
                "SELECT o.order_id, c.customer_name, "
                + "o.order_category, o.order_status, o.order_date "
                + "FROM orders o "
                + "JOIN customers c ON o.customer_id = c.customer_id "
                + "ORDER BY o.order_date DESC, o.order_id DESC "
                + "LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Model model = new Model();

                model.setOrderId(rs.getInt("order_id"));
                model.setCustomerName(rs.getString("customer_name"));
                model.setDressType(rs.getString("order_category"));
                model.setStatus(rs.getString("order_status"));

                if (rs.getDate("order_date") != null) {
                    model.setOrderDate(
                            rs.getDate("order_date").toLocalDate()
                    );
                }

                list.add(model);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    // Monthly Sales - Last 6 Months
public List<Model> getMonthlySales() {

    List<Model> list = new ArrayList<>();

    String sql =
            "SELECT TO_CHAR(month_date, 'Mon YYYY') AS month_name, "
            + "COALESCE(SUM(ip.payment_amount), 0) AS monthly_total "
            + "FROM generate_series("
            + "DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '5 months', "
            + "DATE_TRUNC('month', CURRENT_DATE), "
            + "INTERVAL '1 month') AS month_date "
            + "LEFT JOIN invoice_payments ip "
            + "ON DATE_TRUNC('month', ip.payment_date) = month_date "
            + "GROUP BY month_date "
            + "ORDER BY month_date";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Model model = new Model();

            model.setDressType(rs.getString("month_name"));
            model.setMonthlySales(rs.getDouble("monthly_total"));

            list.add(model);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

// Order Status Count
public List<Model> getOrderStatus() {

    List<Model> list = new ArrayList<>();

    String sql =
            "SELECT order_status, COUNT(*) AS status_count "
            + "FROM orders "
            + "GROUP BY order_status "
            + "ORDER BY order_status";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Model model = new Model();

            model.setStatus(rs.getString("order_status"));
            model.setTotalOrders(rs.getInt("status_count"));

            list.add(model);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}
}