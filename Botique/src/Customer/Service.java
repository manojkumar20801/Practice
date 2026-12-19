
package Customer;

import java.sql.SQLException;
import javafx.collections.ObservableList;

public class Service {

    private final Dao dao = new Dao();

    // CUSTOMER VALIDATION
    private void validateCustomer(Model m) {

        if (m == null) {
            throw new IllegalArgumentException(
                    "Customer details are required.");
        }

        String name = m.getCustomerName() == null
                ? "" : m.getCustomerName().trim();

        String phone = m.getPhone() == null
                ? "" : m.getPhone().trim();

        String email = m.getEmail() == null
                ? "" : m.getEmail().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name is required.");
        }

        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Enter a valid 10-digit phone number.");
        }

        if (!email.isEmpty()
                && !email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }

        m.setCustomerName(name);
        m.setPhone(phone);
        m.setEmail(email);
    }

    // INSERT CUSTOMER
    public int insert(Model m)
            throws ClassNotFoundException, SQLException {

        validateCustomer(m);
        return dao.insert(m);
    }

    // VIEW CUSTOMERS
    public ObservableList<Model> view()
            throws ClassNotFoundException, SQLException {

        return dao.view();
    }

    // UPDATE CUSTOMER
    public int update(Model m)
            throws ClassNotFoundException, SQLException {

        validateCustomer(m);

        if (m.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        return dao.update(m);
    }

    // DELETE CUSTOMER
    public int delete(int customerId)
            throws ClassNotFoundException, SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        return dao.delete(customerId);
    }

    // SEARCH CUSTOMER
    public ObservableList<Model> search(String keyword)
            throws ClassNotFoundException, SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.view();
        }

        return dao.search(keyword.trim());
    }
}
