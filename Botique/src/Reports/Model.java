
package Reports;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Model {

    private int reportId;
    private String reportType;
    private LocalDate reportDate;
    private int totalOrders;
    private BigDecimal totalSales;
    private BigDecimal amountReceived;
    private BigDecimal balance;

    public Model() {
    }

    public Model(int reportId, String reportType,
                 LocalDate reportDate, int totalOrders,
                 BigDecimal totalSales, BigDecimal amountReceived,
                 BigDecimal balance) {

        this.reportId = reportId;
        this.reportType = reportType;
        this.reportDate = reportDate;
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
        this.amountReceived = amountReceived;
        this.balance = balance;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    public BigDecimal getAmountReceived() {
        return amountReceived;
    }

    public void setAmountReceived(BigDecimal amountReceived) {
        this.amountReceived = amountReceived;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
