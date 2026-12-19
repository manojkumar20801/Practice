
package Reports;

import Database.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dao {

    private Connection getConnection()
            throws SQLException, ClassNotFoundException {
        return DBConnection.getConnection();
    }

    // TOTAL SALES
    public BigDecimal getTotalSales()
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM invoices";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // PAYMENTS RECEIVED
    public BigDecimal getPaymentsReceived()
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT COALESCE(SUM(amount_paid), 0) FROM invoices";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // OUTSTANDING BALANCE
    public BigDecimal getOutstandingBalance()
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT COALESCE(SUM(balance_amount), 0) FROM invoices";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // COMPLETED ORDERS
    public int getCompletedOrders()
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT COUNT(*) FROM orders WHERE order_status = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "Completed");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // DATE RANGE REPORTS
    public List<Model> getDateRangeReports(
            LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT
                invoice_date AS report_date,
                COUNT(*) AS total_orders,
                COALESCE(SUM(total_amount), 0) AS total_sales,
                COALESCE(SUM(amount_paid), 0) AS amount_received,
                COALESCE(SUM(balance_amount), 0) AS balance
            FROM invoices
            WHERE invoice_date BETWEEN ? AND ?
            GROUP BY invoice_date
            ORDER BY invoice_date DESC
            """;

        List<Model> reports = new ArrayList<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(fromDate));
            ps.setDate(2, java.sql.Date.valueOf(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Model model = new Model();

                    model.setReportType("Daily Summary");

                    model.setReportDate(
                        rs.getDate("report_date").toLocalDate()
                    );

                    model.setTotalOrders(
                        rs.getInt("total_orders")
                    );

                    model.setTotalSales(
                        rs.getBigDecimal("total_sales")
                    );

                    model.setAmountReceived(
                        rs.getBigDecimal("amount_received")
                    );

                    model.setBalance(
                        rs.getBigDecimal("balance")
                    );

                    reports.add(model);
                }
            }
        }

        return reports;
    }

    // MONTHLY SALES - CURRENT YEAR
    public Map<String, BigDecimal> getMonthlySales()
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT
                EXTRACT(MONTH FROM invoice_date)::INTEGER AS month_number,
                TO_CHAR(invoice_date, 'Mon') AS month_name,
                COALESCE(SUM(total_amount), 0) AS monthly_sales
            FROM invoices
            WHERE invoice_date >= DATE_TRUNC('year', CURRENT_DATE)::DATE
              AND invoice_date < (
                  DATE_TRUNC('year', CURRENT_DATE)
                  + INTERVAL '1 year'
              )::DATE
            GROUP BY
                EXTRACT(MONTH FROM invoice_date),
                TO_CHAR(invoice_date, 'Mon')
            ORDER BY month_number
            """;

        Map<String, BigDecimal> monthlySales = new LinkedHashMap<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String monthName = rs.getString("month_name");
                BigDecimal sales = rs.getBigDecimal("monthly_sales");

                monthlySales.put(monthName, sales);
            }
        }

        return monthlySales;
    }

    // ORDER STATUS SUMMARY
    public Map<String, Integer> getOrderStatusSummary()
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT
                order_status,
                COUNT(*) AS total_orders
            FROM orders
            GROUP BY order_status
            ORDER BY order_status
            """;

        Map<String, Integer> orderStatus = new LinkedHashMap<>();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String status = rs.getString("order_status");
                int count = rs.getInt("total_orders");

                orderStatus.put(status, count);
            }
        }

        return orderStatus;
    }
}
