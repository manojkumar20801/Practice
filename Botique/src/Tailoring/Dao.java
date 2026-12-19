
package Tailoring;

import Database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    // ==========================================
    // GET ALL TAILORING TASKS
    // ==========================================

    public List<Model> getAllTailoringTasks()
            throws ClassNotFoundException, SQLException {

        List<Model> taskList = new ArrayList<>();

        String sql = """
            SELECT
                tt.task_id,
                tt.order_id,
                o.customer_id,
                tt.measurement_id,
                tt.tailor_id,
                c.customer_name,
                tt.garment_type,
                t.tailor_name,
                tt.start_date,
                tt.delivery_date,
                tt.work_status,
                tt.work_notes
            FROM tailoring_tasks tt
            JOIN orders o ON tt.order_id = o.order_id
            JOIN customers c ON o.customer_id = c.customer_id
            JOIN tailors t ON tt.tailor_id = t.tailor_id
            ORDER BY tt.task_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Model model = new Model();

                model.setTaskId(resultSet.getInt("task_id"));
                model.setOrderId(resultSet.getInt("order_id"));
                model.setCustomerId(resultSet.getInt("customer_id"));
                model.setMeasurementId(resultSet.getInt("measurement_id"));
                model.setTailorId(resultSet.getInt("tailor_id"));

                model.setCustomerName(resultSet.getString("customer_name"));
                model.setGarmentType(resultSet.getString("garment_type"));
                model.setTailorName(resultSet.getString("tailor_name"));

                if (resultSet.getDate("start_date") != null) {
                    model.setStartDate(
                            resultSet.getDate("start_date").toLocalDate()
                    );
                }

                if (resultSet.getDate("delivery_date") != null) {
                    model.setDeliveryDate(
                            resultSet.getDate("delivery_date").toLocalDate()
                    );
                }

                model.setWorkStatus(resultSet.getString("work_status"));
                model.setWorkNotes(resultSet.getString("work_notes"));

                taskList.add(model);
            }
        }

        return taskList;
    }

    // ==========================================
    // GET ALL CUSTOMERS
    // ==========================================

    public List<Customer.Model> getAllCustomers()
            throws ClassNotFoundException, SQLException {

        List<Customer.Model> customerList = new ArrayList<>();

        String sql = """
            SELECT customer_id, customer_name, phone, email, address
            FROM customers
            ORDER BY customer_name
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Customer.Model customer = new Customer.Model();

                customer.setCustomerId(resultSet.getInt("customer_id"));
                customer.setCustomerName(resultSet.getString("customer_name"));
                customer.setPhone(resultSet.getString("phone"));
                customer.setEmail(resultSet.getString("email"));
                customer.setAddress(resultSet.getString("address"));

                customerList.add(customer);
            }
        }

        return customerList;
    }

    // ==========================================
    // GET ALL TAILORING CATEGORY ORDERS
    // ==========================================

    public List<Model> getAllOrders()
            throws ClassNotFoundException, SQLException {

        List<Model> orderList = new ArrayList<>();

        String sql = """
            SELECT
                o.order_id,
                o.customer_id,
                c.customer_name
            FROM orders o
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE o.order_category = 'Tailoring'
            ORDER BY o.order_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Model model = new Model();

                model.setOrderId(resultSet.getInt("order_id"));
                model.setCustomerId(resultSet.getInt("customer_id"));
                model.setCustomerName(resultSet.getString("customer_name"));

                orderList.add(model);
            }
        }

        return orderList;
    }

    // ==========================================
    // GET ORDERS BY CUSTOMER
    // ==========================================

    public List<Model> getOrdersByCustomerId(int customerId)
            throws ClassNotFoundException, SQLException {

        List<Model> orderList = new ArrayList<>();

        String sql = """
            SELECT
                o.order_id,
                o.customer_id,
                c.customer_name
            FROM orders o
            JOIN customers c ON o.customer_id = c.customer_id
            WHERE o.customer_id = ?
              AND o.order_category = 'Tailoring'
            ORDER BY o.order_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Model model = new Model();

                    model.setOrderId(resultSet.getInt("order_id"));
                    model.setCustomerId(resultSet.getInt("customer_id"));
                    model.setCustomerName(resultSet.getString("customer_name"));

                    orderList.add(model);
                }
            }
        }

        return orderList;
    }

    // ==========================================
    // GET MEASUREMENTS BY CUSTOMER
    // ==========================================

    public List<Measurements.Model> getMeasurementsByCustomerId(int customerId)
            throws ClassNotFoundException, SQLException {

        List<Measurements.Model> measurementList = new ArrayList<>();

        String sql = """
            SELECT
                measurement_id,
                customer_id,
                measurement_date,
                bust,
                waist,
                hip,
                shoulder,
                sleeve,
                armhole,
                neck,
                length,
                notes
            FROM measurements
            WHERE customer_id = ?
            ORDER BY measurement_date DESC, measurement_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Measurements.Model measurement =
                            new Measurements.Model();

                    measurement.setMeasurementId(
                            resultSet.getInt("measurement_id")
                    );

                    measurement.setCustomerId(
                            resultSet.getInt("customer_id")
                    );

                    if (resultSet.getDate("measurement_date") != null) {
                        measurement.setMeasurementDate(
                                resultSet.getDate("measurement_date")
                                        .toLocalDate()
                        );
                    }

                    measurement.setBust(resultSet.getDouble("bust"));
                    measurement.setWaist(resultSet.getDouble("waist"));
                    measurement.setHip(resultSet.getDouble("hip"));
                    measurement.setShoulder(resultSet.getDouble("shoulder"));
                    measurement.setSleeve(resultSet.getDouble("sleeve"));
                    measurement.setArmhole(resultSet.getDouble("armhole"));
                    measurement.setNeck(resultSet.getDouble("neck"));
                    measurement.setLength(resultSet.getDouble("length"));
                    measurement.setNotes(resultSet.getString("notes"));

                    measurementList.add(measurement);
                }
            }
        }

        return measurementList;
    }

    // ==========================================
    // GET ACTIVE TAILORS FOR TASK DROPDOWN
    // ==========================================

    public List<Model> getActiveTailors()
            throws ClassNotFoundException, SQLException {

        List<Model> tailorList = new ArrayList<>();

        String sql = """
            SELECT tailor_id, tailor_name, phone, status
            FROM tailors
            WHERE status = 'Active'
            ORDER BY tailor_name
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Model model = new Model();

                model.setTailorId(resultSet.getInt("tailor_id"));
                model.setTailorName(resultSet.getString("tailor_name"));
                model.setPhone(resultSet.getString("phone"));
                model.setStatus(resultSet.getString("status"));

                tailorList.add(model);
            }
        }

        return tailorList;
    }

    // ==========================================
    // GET ALL TAILORS - ACTIVE AND INACTIVE
    // ==========================================

    public List<Model> getAllTailors()
            throws ClassNotFoundException, SQLException {

        List<Model> tailorList = new ArrayList<>();

        String sql = """
            SELECT tailor_id, tailor_name, phone, status
            FROM tailors
            ORDER BY tailor_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Model model = new Model();

                model.setTailorId(resultSet.getInt("tailor_id"));
                model.setTailorName(resultSet.getString("tailor_name"));
                model.setPhone(resultSet.getString("phone"));
                model.setStatus(resultSet.getString("status"));

                tailorList.add(model);
            }
        }

        return tailorList;
    }

    // ==========================================
    // SAVE NEW TAILOR
    // ==========================================

    public void saveTailor(Model model)
            throws ClassNotFoundException, SQLException {

        String sql = """
            INSERT INTO tailors (tailor_name, phone, status)
            VALUES (?, ?, 'Active')
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, model.getTailorName());

            if (model.getPhone() == null || model.getPhone().isBlank()) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, model.getPhone().trim());
            }

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Tailor could not be saved.");
            }
        }
    }

    // ==========================================
    // UPDATE EXISTING TAILOR
    // ==========================================

    public void updateTailor(Model model)
            throws ClassNotFoundException, SQLException {

        String sql = """
            UPDATE tailors
            SET tailor_name = ?, phone = ?
            WHERE tailor_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, model.getTailorName());

            if (model.getPhone() == null || model.getPhone().isBlank()) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, model.getPhone().trim());
            }

            statement.setInt(3, model.getTailorId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "No tailor found for the given Tailor ID."
                );
            }
        }
    }

    // ==========================================
    // DEACTIVATE TAILOR
    // ==========================================

    public void deactivateTailor(int tailorId)
            throws ClassNotFoundException, SQLException {

        String sql = """
            UPDATE tailors
            SET status = 'Inactive'
            WHERE tailor_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, tailorId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "No tailor found for the given Tailor ID."
                );
            }
        }
    }

    // ==========================================
    // ACTIVATE TAILOR
    // ==========================================

    public void activateTailor(int tailorId)
            throws ClassNotFoundException, SQLException {

        String sql = """
            UPDATE tailors
            SET status = 'Active'
            WHERE tailor_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, tailorId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "No tailor found for the given Tailor ID."
                );
            }
        }
    }

    // ==========================================
    // VALIDATE TASK REFERENCES
    // ==========================================

    private void validateTaskReferences(Connection connection, Model model)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM orders o
            JOIN customers c
                ON c.customer_id = o.customer_id
            JOIN measurements m
                ON m.customer_id = c.customer_id
            JOIN tailors t
                ON t.tailor_id = ?
            WHERE o.order_id = ?
              AND o.customer_id = ?
              AND o.order_category = 'Tailoring'
              AND m.measurement_id = ?
              AND t.status = 'Active'
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, model.getTailorId());
            statement.setInt(2, model.getOrderId());
            statement.setInt(3, model.getCustomerId());
            statement.setInt(4, model.getMeasurementId());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    throw new SQLException(
                            "Please verify the selected customer, "
                            + "tailoring order, measurement and active tailor."
                    );
                }
            }
        }
    }

    // ==========================================
    // SAVE TAILORING TASK
    // ==========================================

    public void saveTailoringTask(Model model)
            throws ClassNotFoundException, SQLException {

        String sql = """
            INSERT INTO tailoring_tasks
            (
                order_id,
                measurement_id,
                tailor_id,
                garment_type,
                start_date,
                delivery_date,
                work_status,
                work_notes
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DBConnection.getConnection()) {

            validateTaskReferences(connection, model);

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, model.getOrderId());
                statement.setInt(2, model.getMeasurementId());
                statement.setInt(3, model.getTailorId());
                statement.setString(4, model.getGarmentType());

                statement.setDate(
                        5,
                        java.sql.Date.valueOf(model.getStartDate())
                );

                statement.setDate(
                        6,
                        java.sql.Date.valueOf(model.getDeliveryDate())
                );

                statement.setString(7, model.getWorkStatus());
                statement.setString(8, model.getWorkNotes());

                if (statement.executeUpdate() == 0) {
                    throw new SQLException(
                            "Tailoring task could not be saved."
                    );
                }
            }
        }
    }

    // ==========================================
    // UPDATE TAILORING TASK
    // ==========================================

    public void updateTailoringTask(Model model)
            throws ClassNotFoundException, SQLException {

        String sql = """
            UPDATE tailoring_tasks SET
                order_id = ?,
                measurement_id = ?,
                tailor_id = ?,
                garment_type = ?,
                start_date = ?,
                delivery_date = ?,
                work_status = ?,
                work_notes = ?
            WHERE task_id = ?
            """;

        try (Connection connection = DBConnection.getConnection()) {

            validateTaskReferences(connection, model);

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, model.getOrderId());
                statement.setInt(2, model.getMeasurementId());
                statement.setInt(3, model.getTailorId());
                statement.setString(4, model.getGarmentType());

                statement.setDate(
                        5,
                        java.sql.Date.valueOf(model.getStartDate())
                );

                statement.setDate(
                        6,
                        java.sql.Date.valueOf(model.getDeliveryDate())
                );

                statement.setString(7, model.getWorkStatus());
                statement.setString(8, model.getWorkNotes());
                statement.setInt(9, model.getTaskId());

                if (statement.executeUpdate() == 0) {
                    throw new SQLException(
                            "No tailoring task found for the given Task ID."
                    );
                }
            }
        }
    }

    // ==========================================
    // DELETE TAILORING TASK
    // ==========================================

    public void deleteTailoringTask(int taskId)
            throws ClassNotFoundException, SQLException {

        String sql = """
            DELETE FROM tailoring_tasks
            WHERE task_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "No tailoring task found."
                );
            }
        }
    }
}
