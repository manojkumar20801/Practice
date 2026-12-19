
package Billing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Model {

    // Invoice Details
    private int invoiceId;
    private int orderId;
    private String customerName;
    private LocalDate invoiceDate;

    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balanceAmount;

    private String paymentMethod;
    private String paymentStatus;
    private String paymentNotes;

    // Legacy Final Payment Fields
    private BigDecimal finalPaymentAmount;
    private LocalDate finalPaymentDate;
    private String finalPaymentMethod;

    // Individual Payment Details
    private int paymentId;
    private BigDecimal individualPaymentAmount;
    private LocalDate individualPaymentDate;
    private String individualPaymentMethod;
    private String individualPaymentNotes;

    // Multiple Payment History
    private List<Model> paymentHistory = new ArrayList<>();

    // Default Constructor
    public Model() {
    }

    // Existing Constructor
    public Model(int invoiceId, int orderId, String customerName,
            LocalDate invoiceDate, BigDecimal totalAmount,
            BigDecimal amountPaid, BigDecimal balanceAmount,
            String paymentMethod, String paymentStatus,
            String paymentNotes) {

        this(invoiceId, orderId, customerName, invoiceDate,
                totalAmount, amountPaid, balanceAmount,
                paymentMethod, paymentStatus, paymentNotes,
                BigDecimal.ZERO, null, null);
    }

    // Existing Updated Constructor
    public Model(int invoiceId, int orderId, String customerName,
            LocalDate invoiceDate, BigDecimal totalAmount,
            BigDecimal amountPaid, BigDecimal balanceAmount,
            String paymentMethod, String paymentStatus,
            String paymentNotes, BigDecimal finalPaymentAmount,
            LocalDate finalPaymentDate, String finalPaymentMethod) {

        this.invoiceId = invoiceId;
        this.orderId = orderId;
        this.customerName = customerName;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.amountPaid = amountPaid;
        this.balanceAmount = balanceAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentNotes = paymentNotes;
        this.finalPaymentAmount = finalPaymentAmount;
        this.finalPaymentDate = finalPaymentDate;
        this.finalPaymentMethod = finalPaymentMethod;
    }

    // Invoice Getters and Setters

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getBalanceAmount() {
        return balanceAmount;
    }

    public void setBalanceAmount(BigDecimal balanceAmount) {
        this.balanceAmount = balanceAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentNotes() {
        return paymentNotes;
    }

    public void setPaymentNotes(String paymentNotes) {
        this.paymentNotes = paymentNotes;
    }

    // Legacy Final Payment Getters and Setters

    public BigDecimal getFinalPaymentAmount() {
        return finalPaymentAmount;
    }

    public void setFinalPaymentAmount(BigDecimal finalPaymentAmount) {
        this.finalPaymentAmount = finalPaymentAmount;
    }

    public LocalDate getFinalPaymentDate() {
        return finalPaymentDate;
    }

    public void setFinalPaymentDate(LocalDate finalPaymentDate) {
        this.finalPaymentDate = finalPaymentDate;
    }

    public String getFinalPaymentMethod() {
        return finalPaymentMethod;
    }

    public void setFinalPaymentMethod(String finalPaymentMethod) {
        this.finalPaymentMethod = finalPaymentMethod;
    }

    // Individual Payment Getters and Setters

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getIndividualPaymentAmount() {
        return individualPaymentAmount;
    }

    public void setIndividualPaymentAmount(BigDecimal individualPaymentAmount) {
        this.individualPaymentAmount = individualPaymentAmount;
    }

    public LocalDate getIndividualPaymentDate() {
        return individualPaymentDate;
    }

    public void setIndividualPaymentDate(LocalDate individualPaymentDate) {
        this.individualPaymentDate = individualPaymentDate;
    }

    public String getIndividualPaymentMethod() {
        return individualPaymentMethod;
    }

    public void setIndividualPaymentMethod(String individualPaymentMethod) {
        this.individualPaymentMethod = individualPaymentMethod;
    }

    public String getIndividualPaymentNotes() {
        return individualPaymentNotes;
    }

    public void setIndividualPaymentNotes(String individualPaymentNotes) {
        this.individualPaymentNotes = individualPaymentNotes;
    }

    // Multiple Payment History

    public List<Model> getPaymentHistory() {
        return paymentHistory;
    }

    public void setPaymentHistory(List<Model> paymentHistory) {
        this.paymentHistory = paymentHistory != null
                ? paymentHistory : new ArrayList<>();
    }
}
