
package Billing;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class Service {

    private final Dao dao = new Dao();

    // ==========================================
    // 1. VIEW ALL INVOICES
    // ==========================================

    public List<Model> viewInvoices()
            throws SQLException, ClassNotFoundException {

        return dao.view();
    }

    // ==========================================
    // 2. SAVE NEW INVOICE
    // ==========================================

    public boolean saveInvoice(Model model)
            throws SQLException, ClassNotFoundException {

        validateInvoice(model);

        Dao.OrderOption order = validateOrderAmounts(model);

        BigDecimal total = order.getTotalAmount();
        BigDecimal advance = order.getAdvanceAmount();

        BigDecimal balance = total.subtract(advance);

        model.setTotalAmount(total);
        model.setAmountPaid(advance);
        model.setBalanceAmount(balance);

        if (advance.compareTo(BigDecimal.ZERO) == 0) {

            model.setPaymentStatus("Pending");
            model.setPaymentMethod(null);

        } else if (balance.compareTo(BigDecimal.ZERO) == 0) {

            model.setPaymentStatus("Paid");

            model.setPaymentMethod(
                    "Advance (method not recorded)"
            );

        } else {

            model.setPaymentStatus("Partial");

            model.setPaymentMethod(
                    "Advance (method not recorded)"
            );
        }

        // Legacy final-payment fields are not used.
        model.setFinalPaymentAmount(BigDecimal.ZERO);
        model.setFinalPaymentDate(null);
        model.setFinalPaymentMethod(null);

        return dao.insert(model);
    }

    // ==========================================
    // 3. UPDATE INVOICE DETAILS
    // ==========================================

    public boolean updateInvoice(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null || model.getInvoiceId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid invoice is required."
            );
        }

        validateInvoice(model);

        Model existingInvoice = null;

        List<Model> invoices = dao.view();

        for (Model invoice : invoices) {

            if (invoice.getInvoiceId() == model.getInvoiceId()) {

                existingInvoice = invoice;
                break;
            }
        }

        if (existingInvoice == null) {

            throw new IllegalArgumentException(
                    "Invoice not found."
            );
        }

        // Financial values cannot be modified through Edit Invoice.
        if (!sameAmount(
                model.getTotalAmount(),
                existingInvoice.getTotalAmount()
        )
                || !sameAmount(
                        model.getAmountPaid(),
                        existingInvoice.getAmountPaid()
                )
                || !sameAmount(
                        model.getBalanceAmount(),
                        existingInvoice.getBalanceAmount()
                )
                || !sameText(
                        model.getPaymentStatus(),
                        existingInvoice.getPaymentStatus()
                )) {

            throw new IllegalArgumentException(
                    "Payment amounts cannot be changed through invoice editing. "
                    + "Use the Add Payment option."
            );
        }

        // Preserve existing legacy values.
        model.setFinalPaymentAmount(
                existingInvoice.getFinalPaymentAmount()
        );

        model.setFinalPaymentDate(
                existingInvoice.getFinalPaymentDate()
        );

        model.setFinalPaymentMethod(
                existingInvoice.getFinalPaymentMethod()
        );

        return dao.update(model);
    }

    // ==========================================
    // 4. DELETE INVOICE
    // ==========================================

    public boolean deleteInvoice(int invoiceId)
            throws SQLException, ClassNotFoundException {

        if (invoiceId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid invoice ID."
            );
        }

        return dao.delete(invoiceId);
    }

    // ==========================================
    // 5. SEARCH INVOICES
    // ==========================================

    public List<Model> searchInvoices(String keyword)
            throws SQLException, ClassNotFoundException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.view();
        }

        return dao.search(keyword.trim());
    }

    // ==========================================
    // 6. GET AVAILABLE ORDERS
    // ==========================================

    public List<Dao.OrderOption> getAvailableOrders()
            throws SQLException, ClassNotFoundException {

        return dao.getAvailableOrders();
    }

    // ==========================================
    // 7. GET ORDER DETAILS
    // ==========================================

    public Dao.OrderOption getOrderDetails(int orderId)
            throws SQLException, ClassNotFoundException {

        if (orderId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid order ID."
            );
        }

        return dao.getOrderDetails(orderId);
    }

    // ==========================================
    // 8. ADD PARTIAL PAYMENT
    // ==========================================

    public boolean addPayment(Model payment)
            throws SQLException, ClassNotFoundException {

        if (payment == null) {

            throw new IllegalArgumentException(
                    "Payment details are required."
            );
        }

        if (payment.getInvoiceId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid invoice is required."
            );
        }

        if (payment.getIndividualPaymentAmount() == null
                || payment.getIndividualPaymentAmount()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (payment.getIndividualPaymentDate() == null) {

            throw new IllegalArgumentException(
                    "Payment date is required."
            );
        }

        if (payment.getIndividualPaymentMethod() == null
                || payment.getIndividualPaymentMethod().isBlank()) {

            throw new IllegalArgumentException(
                    "Please select a payment method."
            );
        }

        return dao.addPayment(payment);
    }

    // ==========================================
    // 9. GET PAYMENT HISTORY
    // ==========================================

    public List<Model> getPaymentHistory(int invoiceId)
            throws SQLException, ClassNotFoundException {

        if (invoiceId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid invoice ID."
            );
        }

        return dao.getPaymentHistory(invoiceId);
    }

    // ==========================================
    // 10. VALIDATE INVOICE
    // ==========================================

    private void validateInvoice(Model model) {

        if (model == null) {

            throw new IllegalArgumentException(
                    "Invoice details are required."
            );
        }

        if (model.getOrderId() <= 0) {

            throw new IllegalArgumentException(
                    "Please select a valid order."
            );
        }

        if (model.getInvoiceDate() == null) {

            throw new IllegalArgumentException(
                    "Invoice date is required."
            );
        }

        if (model.getTotalAmount() == null
                || model.getTotalAmount()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Invoice total must be greater than zero."
            );
        }
    }

    // ==========================================
    // 11. VALIDATE ORDER AMOUNTS
    // ==========================================

    private Dao.OrderOption validateOrderAmounts(Model model)
            throws SQLException, ClassNotFoundException {

        Dao.OrderOption order =
                dao.getOrderDetails(model.getOrderId());

        if (order == null) {

            throw new IllegalArgumentException(
                    "Selected order was not found."
            );
        }

        BigDecimal orderTotal = order.getTotalAmount();
        BigDecimal advance = order.getAdvanceAmount();

        if (orderTotal == null
                || orderTotal.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Order total must be greater than zero."
            );
        }

        if (advance == null
                || advance.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Invalid order advance amount."
            );
        }

        if (advance.compareTo(orderTotal) > 0) {

            throw new IllegalArgumentException(
                    "Advance cannot exceed order total."
            );
        }

        if (model.getTotalAmount().compareTo(orderTotal) != 0) {

            throw new IllegalArgumentException(
                    "Invoice total must match the selected order total."
            );
        }

        return order;
    }

    // ==========================================
    // 12. COMPARE MONETARY VALUES
    // ==========================================

    private boolean sameAmount(
            BigDecimal first,
            BigDecimal second) {

        if (first == null && second == null) {
            return true;
        }

        if (first == null || second == null) {
            return false;
        }

        return first.compareTo(second) == 0;
    }

    // ==========================================
    // 13. COMPARE TEXT VALUES
    // ==========================================

    private boolean sameText(String first, String second) {

        if (first == null) {
            return second == null;
        }

        return first.equals(second);
    }
}
