package dashboard;

import java.util.List;

public class Service {

    private final Dao dao = new Dao();

    // Dashboard Summary
    public Model getDashboardSummary() {
        return dao.getDashboardSummary();
    }

    // Recent Orders
    public List<Model> getRecentOrders() {
        return dao.getRecentOrders();
    }

    // Monthly Sales Chart
    public List<Model> getMonthlySales() {
        return dao.getMonthlySales();
    }

    // Order Status Chart
    public List<Model> getOrderStatus() {
        return dao.getOrderStatus();
    }
}