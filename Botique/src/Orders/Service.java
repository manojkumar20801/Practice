
package Orders;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javafx.collections.ObservableList;

public class Service {

    private final Dao dao = new Dao();

    // VALIDATE ORDER HEADER
    public boolean validateOrder(Model order) {

        if (order == null) {
            return false;
        }

        if (order.getCustomerId() <= 0) {
            return false;
        }

        LocalDate orderDate = order.getOrderDate();
        LocalDate deliveryDate = order.getDeliveryDate();

        if (orderDate == null || deliveryDate == null) {
            return false;
        }

        if (deliveryDate.isBefore(orderDate)) {
            return false;
        }

        if (order.getOrderType() == null
                || order.getOrderType().trim().isEmpty()) {
            return false;
        }

        if (order.getOrderStatus() == null
                || order.getOrderStatus().trim().isEmpty()) {
            return false;
        }

        if (order.getOrderCategory() == null) {
            order.setOrderCategory("Tailoring");
        }

        String category = order.getOrderCategory().trim();

        if (!category.equals("Tailoring")
                && !category.equals("Product Sale")) {
            return false;
        }

        order.setOrderCategory(category);

        BigDecimal total = order.getTotalAmount();
        BigDecimal advance = order.getAdvanceAmount();

        if (total == null
                || total.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        if (advance == null
                || advance.compareTo(BigDecimal.ZERO) < 0
                || advance.compareTo(total) > 0) {
            return false;
        }

        return true;
    }

    // VALIDATE ORDER ITEMS - SAVE ONLY
    private boolean validateOrderItems(Model order) {

        List<Model> items = order.getOrderItems();
        String category = order.getOrderCategory();

        if ("Product Sale".equals(category)) {

            if (items == null || items.isEmpty()) {
                return false;
            }

            BigDecimal itemsTotal = BigDecimal.ZERO;

            for (Model item : items) {

                if (!isValidItem(item)) {
                    return false;
                }

                BigDecimal lineTotal = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                itemsTotal = itemsTotal.add(lineTotal);
            }

            return itemsTotal.compareTo(order.getTotalAmount()) == 0;
        }

        // Tailoring materials are optional.
        if ("Tailoring".equals(category) && items != null) {

            for (Model item : items) {

                if (!isValidItem(item)) {
                    return false;
                }
            }
        }

        return true;
    }

    // COMMON ITEM VALIDATION
    private boolean isValidItem(Model item) {

        return item != null
                && item.getProductId() > 0
                && item.getQuantity() > 0
                && item.getUnitPrice() != null
                && item.getUnitPrice().compareTo(
                        BigDecimal.ZERO) >= 0;
    }

    // VIEW ORDERS
    public ObservableList<Model> viewOrders()
            throws ClassNotFoundException, SQLException {

        return dao.view();
    }

    // SAVE ORDER
    public int saveOrder(Model order)
            throws ClassNotFoundException, SQLException {

        if (!validateOrder(order)) {
            return 0;
        }

        if (!validateOrderItems(order)) {
            return 0;
        }

        return dao.insert(order);
    }

    // UPDATE ORDER
    // Existing order items are not modified here.
    public int updateOrder(Model order)
            throws ClassNotFoundException, SQLException {

        if (order == null || order.getOrderId() <= 0) {
            return 0;
        }

        if (!validateOrder(order)) {
            return 0;
        }

        return dao.update(order);
    }

    // DELETE ORDER
    public int deleteOrder(int orderId)
            throws ClassNotFoundException, SQLException {

        if (orderId <= 0) {
            return 0;
        }

        return dao.delete(orderId);
    }

    // SEARCH ORDERS
    public ObservableList<Model> searchOrders(String keyword)
            throws ClassNotFoundException, SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.view();
        }

        return dao.search(keyword.trim());
    }

    // GET ORDER ITEMS FOR VIEW POPUP
    public ObservableList<Model> getOrderItems(int orderId)
            throws ClassNotFoundException, SQLException {

        if (orderId <= 0) {
            return javafx.collections.FXCollections.observableArrayList();
        }

        return dao.getOrderItems(orderId);
    }
}
