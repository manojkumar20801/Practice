
package Reports;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Service {

    private final Dao dao = new Dao();

    // TOTAL SALES
    public BigDecimal getTotalSales()
            throws SQLException, ClassNotFoundException {
        return dao.getTotalSales();
    }

    // COMPLETED ORDERS
    public int getCompletedOrders()
            throws SQLException, ClassNotFoundException {
        return dao.getCompletedOrders();
    }

    // PAYMENTS RECEIVED
    public BigDecimal getPaymentsReceived()
            throws SQLException, ClassNotFoundException {
        return dao.getPaymentsReceived();
    }

    // OUTSTANDING BALANCE
    public BigDecimal getOutstandingBalance()
            throws SQLException, ClassNotFoundException {
        return dao.getOutstandingBalance();
    }

    // DATE RANGE REPORTS
    public List<Model> getDateRangeReports(
            LocalDate fromDate, LocalDate toDate)
            throws SQLException, ClassNotFoundException {

        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException(
                "Please select both From Date and To Date."
            );
        }

        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                "From Date cannot be after To Date."
            );
        }

        return dao.getDateRangeReports(fromDate, toDate);
    }

    // MONTHLY SALES CHART
    public Map<String, BigDecimal> getMonthlySales()
            throws SQLException, ClassNotFoundException {
        return dao.getMonthlySales();
    }

    // ORDER STATUS PIE CHART
    public Map<String, Integer> getOrderStatusSummary()
            throws SQLException, ClassNotFoundException {
        return dao.getOrderStatusSummary();
    }
}
