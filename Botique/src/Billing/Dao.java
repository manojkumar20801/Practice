
package Billing;

import Database.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    private static final String ADVANCE_METHOD =
            "Advance (method not recorded)";

    // ==========================================
    // 1. VIEW ALL INVOICES
    // ==========================================

    public List<Model> view()
            throws SQLException, ClassNotFoundException {

        List<Model> invoiceList = new ArrayList<>();

        String sql = """
            SELECT i.invoice_id,
                   i.order_id,
                   c.customer_name,
                   i.invoice_date,
                   i.total_amount,
                   i.amount_paid,
                   i.balance_amount,
                   i.payment_method,
                   i.payment_status,
                   i.payment_notes,
                   i.final_payment_amount,
                   i.final_payment_date,
                   i.final_payment_method
            FROM invoices i
            JOIN orders o ON i.order_id = o.order_id
            JOIN customers c ON o.customer_id = c.customer_id
            ORDER BY i.invoice_id DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                invoiceList.add(mapInvoice(rs));
            }
        }

        return invoiceList;
    }

    // ==========================================
    // 2. INSERT INVOICE + INITIAL ADVANCE
    // ==========================================

    public boolean insert(Model model)
            throws SQLException, ClassNotFoundException {

        validateInvoiceForInsert(model);

        BigDecimal total = model.getTotalAmount();
        BigDecimal advance = model.getAmountPaid();
        BigDecimal balance = model.getBalanceAmount();

        String initialPaymentMethod =
                advance.compareTo(BigDecimal.ZERO) > 0
                ? ADVANCE_METHOD : null;

        String invoiceSql = """
            INSERT INTO invoices
            (order_id, invoice_date, total_amount,
             amount_paid, balance_amount, payment_method,
             payment_status, payment_notes,
             final_payment_amount, final_payment_date,
             final_payment_method)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String paymentSql = """
            INSERT INTO invoice_payments
            (invoice_id, payment_amount, payment_date,
             payment_method, payment_notes)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection()) {

            boolean originalAutoCommit = con.getAutoCommit();

            con.setAutoCommit(false);

            try {

                int invoiceId;

                try (PreparedStatement ps = con.prepareStatement(
                        invoiceSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, model.getOrderId());

                    ps.setDate(2,
                            java.sql.Date.valueOf(
                                    model.getInvoiceDate()));

                    ps.setBigDecimal(3, total);
                    ps.setBigDecimal(4, advance);
                    ps.setBigDecimal(5, balance);

                    if (initialPaymentMethod == null) {
                        ps.setNull(6, Types.VARCHAR);
                    } else {
                        ps.setString(6, initialPaymentMethod);
                    }

                    ps.setString(7, model.getPaymentStatus());
                    ps.setString(8, model.getPaymentNotes());

                    ps.setBigDecimal(9, BigDecimal.ZERO);
                    ps.setNull(10, Types.DATE);
                    ps.setNull(11, Types.VARCHAR);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Invoice creation failed.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Invoice ID could not be generated.");
                        }

                        invoiceId = keys.getInt(1);
                    }
                }

                // Record previously received advance.
                if (advance.compareTo(BigDecimal.ZERO) > 0) {

                    try (PreparedStatement ps =
                            con.prepareStatement(paymentSql)) {

                        ps.setInt(1, invoiceId);
                        ps.setBigDecimal(2, advance);

                        // Original advance date is unavailable.
                        // Invoice date is used as the record date.
                        ps.setDate(3,
                                java.sql.Date.valueOf(
                                        model.getInvoiceDate()));

                        ps.setString(4, ADVANCE_METHOD);

                        ps.setString(5,
                                "Previously received advance. "
                                + "Original payment date and method "
                                + "were not recorded.");

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Advance payment recording failed.");
                        }
                    }
                }

                con.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }

                throw ex;

            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    // ==========================================
    // 3. VALIDATE INVOICE BEFORE INSERT
    // ==========================================

    private void validateInvoiceForInsert(Model model)
            throws SQLException {

        if (model == null) {
            throw new SQLException(
                    "Invoice details are required.");
        }

        if (model.getOrderId() <= 0) {
            throw new SQLException(
                    "Valid order is required.");
        }

        if (model.getInvoiceDate() == null) {
            throw new SQLException(
                    "Invoice date is required.");
        }

        BigDecimal total = model.getTotalAmount();
        BigDecimal advance = model.getAmountPaid();
        BigDecimal balance = model.getBalanceAmount();

        if (total == null || advance == null || balance == null) {
            throw new SQLException(
                    "Invoice payment amounts are required.");
        }

        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException(
                    "Invoice total must be greater than zero.");
        }

        if (advance.compareTo(BigDecimal.ZERO) < 0
                || advance.compareTo(total) > 0) {

            throw new SQLException(
                    "Invalid advance amount.");
        }

        BigDecimal expectedBalance = total.subtract(advance);

        if (balance.compareTo(expectedBalance) != 0) {
            throw new SQLException(
                    "Invoice balance amount is incorrect.");
        }

        String expectedStatus;

        if (advance.compareTo(BigDecimal.ZERO) == 0) {
            expectedStatus = "Pending";
        } else if (expectedBalance.compareTo(BigDecimal.ZERO) == 0) {
            expectedStatus = "Paid";
        } else {
            expectedStatus = "Partial";
        }

        if (!expectedStatus.equals(model.getPaymentStatus())) {
            throw new SQLException(
                    "Invoice payment status is incorrect.");
        }
    }

    // ==========================================
    // 4. UPDATE INVOICE METADATA ONLY
    // ==========================================

    public boolean update(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null || model.getInvoiceId() <= 0) {
            throw new SQLException(
                    "Valid invoice is required.");
        }

        if (model.getInvoiceDate() == null) {
            throw new SQLException(
                    "Invoice date is required.");
        }

        String sql = """
            UPDATE invoices
            SET invoice_date = ?,
                payment_notes = ?
            WHERE invoice_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1,
                    java.sql.Date.valueOf(
                            model.getInvoiceDate()));

            ps.setString(2, model.getPaymentNotes());
            ps.setInt(3, model.getInvoiceId());

            return ps.executeUpdate() == 1;
        }
    }

    // ==========================================
    // 5. DELETE INVOICE
    // ==========================================

    public boolean delete(int invoiceId)
            throws SQLException, ClassNotFoundException {

        if (invoiceId <= 0) {
            throw new SQLException(
                    "Invalid invoice ID.");
        }

        String sql =
                "DELETE FROM invoices WHERE invoice_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            return ps.executeUpdate() == 1;
        }
    }

    // ==========================================
    // 6. SEARCH INVOICES
    // ==========================================

    public List<Model> search(String keyword)
            throws SQLException, ClassNotFoundException {

        List<Model> invoiceList = new ArrayList<>();

        String sql = """
            SELECT i.invoice_id,
                   i.order_id,
                   c.customer_name,
                   i.invoice_date,
                   i.total_amount,
                   i.amount_paid,
                   i.balance_amount,
                   i.payment_method,
                   i.payment_status,
                   i.payment_notes,
                   i.final_payment_amount,
                   i.final_payment_date,
                   i.final_payment_method
            FROM invoices i
            JOIN orders o ON i.order_id = o.order_id
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE CAST(i.invoice_id AS TEXT) ILIKE ?
               OR CAST(i.order_id AS TEXT) ILIKE ?
               OR c.customer_name ILIKE ?
               OR i.payment_status ILIKE ?
            ORDER BY i.invoice_id DESC
            """;

        String searchValue = "%"
                + (keyword != null ? keyword.trim() : "")
                + "%";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);
            ps.setString(4, searchValue);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    invoiceList.add(mapInvoice(rs));
                }
            }
        }

        return invoiceList;
    }

    // ==========================================
    // 7. GET AVAILABLE ORDERS
    // ==========================================

    public List<OrderOption> getAvailableOrders()
            throws SQLException, ClassNotFoundException {

        List<OrderOption> orderList = new ArrayList<>();

        String sql = """
            SELECT o.order_id,
                   c.customer_name,
                   o.total_amount,
                   COALESCE(o.advance_amount, 0) AS advance_amount
            FROM orders o
            JOIN customers c ON o.customer_id = c.customer_id
            LEFT JOIN invoices i ON o.order_id = i.order_id
            WHERE i.invoice_id IS NULL
              AND COALESCE(o.order_status, '') <> 'Cancelled'
            ORDER BY o.order_id DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                orderList.add(new OrderOption(
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getBigDecimal("total_amount"),
                        rs.getBigDecimal("advance_amount")
                ));
            }
        }

        return orderList;
    }

    // ==========================================
    // 8. GET ORDER DETAILS
    // ==========================================

    public OrderOption getOrderDetails(int orderId)
            throws SQLException, ClassNotFoundException {

        if (orderId <= 0) {
            throw new SQLException(
                    "Invalid order ID.");
        }

        String sql = """
            SELECT o.order_id,
                   c.customer_name,
                   o.total_amount,
                   COALESCE(o.advance_amount, 0) AS advance_amount
            FROM orders o
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE o.order_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new OrderOption(
                            rs.getInt("order_id"),
                            rs.getString("customer_name"),
                            rs.getBigDecimal("total_amount"),
                            rs.getBigDecimal("advance_amount")
                    );
                }
            }
        }

        return null;
    }

    // ==========================================
    // 9. ADD PARTIAL PAYMENT
    // ==========================================

    public boolean addPayment(Model payment)
            throws SQLException, ClassNotFoundException {

        if (payment == null) {
            throw new SQLException(
                    "Payment details are required.");
        }

        if (payment.getInvoiceId() <= 0) {
            throw new SQLException(
                    "Valid invoice ID is required.");
        }

        String lockSql = """
            SELECT total_amount, amount_paid
            FROM invoices
            WHERE invoice_id = ?
            FOR UPDATE
            """;

        String insertSql = """
            INSERT INTO invoice_payments
            (invoice_id, payment_amount, payment_date,
             payment_method, payment_notes)
            VALUES (?, ?, ?, ?, ?)
            """;

        String updateSql = """
            UPDATE invoices
            SET amount_paid = ?,
                balance_amount = ?,
                payment_status = ?
            WHERE invoice_id = ?
            """;

        try (Connection con = DBConnection.getConnection()) {

            boolean originalAutoCommit = con.getAutoCommit();

            con.setAutoCommit(false);

            try {

                BigDecimal totalAmount;
                BigDecimal currentPaid;

                // Lock invoice row.
                try (PreparedStatement ps =
                        con.prepareStatement(lockSql)) {

                    ps.setInt(1, payment.getInvoiceId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Invoice not found.");
                        }

                        totalAmount =
                                rs.getBigDecimal("total_amount");

                        currentPaid =
                                rs.getBigDecimal("amount_paid");
                    }
                }

                if (totalAmount == null || currentPaid == null) {
                    throw new SQLException(
                            "Invoice payment details are invalid.");
                }

                BigDecimal paymentAmount =
                        payment.getIndividualPaymentAmount();

                if (paymentAmount == null
                        || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

                    throw new SQLException(
                            "Payment amount must be greater than zero.");
                }

                if (payment.getIndividualPaymentDate() == null) {
                    throw new SQLException(
                            "Payment date is required.");
                }

                String method =
                        payment.getIndividualPaymentMethod();

                if (method == null || method.isBlank()) {
                    throw new SQLException(
                            "Payment method is required.");
                }

                BigDecimal newPaid =
                        currentPaid.add(paymentAmount);

                if (newPaid.compareTo(totalAmount) > 0) {
                    throw new SQLException(
                            "Payment amount cannot exceed "
                            + "the outstanding balance.");
                }

                BigDecimal newBalance =
                        totalAmount.subtract(newPaid);

                String status =
                        newBalance.compareTo(BigDecimal.ZERO) == 0
                        ? "Paid" : "Partial";

                // Insert payment history.
                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setInt(1, payment.getInvoiceId());
                    ps.setBigDecimal(2, paymentAmount);

                    ps.setDate(3,
                            java.sql.Date.valueOf(
                                    payment.getIndividualPaymentDate()));

                    ps.setString(4, method);
                    ps.setString(5,
                            payment.getIndividualPaymentNotes());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Payment record could not be saved.");
                    }
                }

                // Update invoice summary.
                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setBigDecimal(1, newPaid);
                    ps.setBigDecimal(2, newBalance);
                    ps.setString(3, status);
                    ps.setInt(4, payment.getInvoiceId());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Invoice payment summary update failed.");
                    }
                }

                con.commit();

                return true;

            } catch (SQLException | RuntimeException ex) {

                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }

                throw ex;

            } finally {
                con.setAutoCommit(originalAutoCommit);
            }
        }
    }

    // ==========================================
    // 10. GET PAYMENT HISTORY
    // ==========================================

    public List<Model> getPaymentHistory(int invoiceId)
            throws SQLException, ClassNotFoundException {

        if (invoiceId <= 0) {
            throw new SQLException(
                    "Invalid invoice ID.");
        }

        List<Model> history = new ArrayList<>();

        String sql = """
            SELECT payment_id,
                   invoice_id,
                   payment_amount,
                   payment_date,
                   payment_method,
                   payment_notes
            FROM invoice_payments
            WHERE invoice_id = ?
            ORDER BY payment_date ASC, payment_id ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Model payment = new Model();

                    payment.setPaymentId(
                            rs.getInt("payment_id"));

                    payment.setInvoiceId(
                            rs.getInt("invoice_id"));

                    payment.setIndividualPaymentAmount(
                            rs.getBigDecimal("payment_amount"));

                    java.sql.Date paymentDate =
                            rs.getDate("payment_date");

                    payment.setIndividualPaymentDate(
                            paymentDate != null
                            ? paymentDate.toLocalDate() : null);

                    payment.setIndividualPaymentMethod(
                            rs.getString("payment_method"));

                    payment.setIndividualPaymentNotes(
                            rs.getString("payment_notes"));

                    history.add(payment);
                }
            }
        }

        return history;
    }

    // ==========================================
    // 11. MAP RESULTSET TO INVOICE MODEL
    // ==========================================

    private Model mapInvoice(ResultSet rs)
            throws SQLException {

        Model model = new Model();

        model.setInvoiceId(rs.getInt("invoice_id"));
        model.setOrderId(rs.getInt("order_id"));
        model.setCustomerName(rs.getString("customer_name"));

        java.sql.Date invoiceDate =
                rs.getDate("invoice_date");

        model.setInvoiceDate(
                invoiceDate != null
                ? invoiceDate.toLocalDate() : null);

        model.setTotalAmount(
                rs.getBigDecimal("total_amount"));

        model.setAmountPaid(
                rs.getBigDecimal("amount_paid"));

        model.setBalanceAmount(
                rs.getBigDecimal("balance_amount"));

        model.setPaymentMethod(
                rs.getString("payment_method"));

        model.setPaymentStatus(
                rs.getString("payment_status"));

        model.setPaymentNotes(
                rs.getString("payment_notes"));

        model.setFinalPaymentAmount(
                rs.getBigDecimal("final_payment_amount"));

        java.sql.Date finalDate =
                rs.getDate("final_payment_date");

        model.setFinalPaymentDate(
                finalDate != null
                ? finalDate.toLocalDate() : null);

        model.setFinalPaymentMethod(
                rs.getString("final_payment_method"));

        return model;
    }

    // ==========================================
    // 12. ORDER COMBOBOX MODEL
    // ==========================================

    public static class OrderOption {

        private int orderId;
        private String customerName;
        private BigDecimal totalAmount;
        private BigDecimal advanceAmount;

        public OrderOption(
                int orderId,
                String customerName,
                BigDecimal totalAmount,
                BigDecimal advanceAmount) {

            this.orderId = orderId;
            this.customerName = customerName;

            this.totalAmount = totalAmount != null
                    ? totalAmount : BigDecimal.ZERO;

            this.advanceAmount = advanceAmount != null
                    ? advanceAmount : BigDecimal.ZERO;
        }

        public int getOrderId() {
            return orderId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public BigDecimal getAdvanceAmount() {
            return advanceAmount;
        }

        @Override
        public String toString() {
            return "Order #" + orderId
                    + " - " + customerName;
        }
    }
}
