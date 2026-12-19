
package Tailoring;

import java.sql.SQLException;
import java.util.List;

public class Service {

    private final Dao dao;

    public Service() {
        this.dao = new Dao();
    }

    // ==========================================
    // EXISTING TAILORING METHODS
    // ==========================================

    // Get All Tailoring Tasks
    public List<Model> getAllTailoringTasks()
            throws ClassNotFoundException, SQLException {

        return dao.getAllTailoringTasks();
    }

    // Get All Customers
    public List<Customer.Model> getAllCustomers()
            throws ClassNotFoundException, SQLException {

        return dao.getAllCustomers();
    }

    // Get Tailoring Orders For Selected Customer
    public List<Model> getOrdersByCustomerId(int customerId)
            throws ClassNotFoundException, SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid customer."
            );
        }

        return dao.getOrdersByCustomerId(customerId);
    }

    // Get Measurements For Selected Customer
    public List<Measurements.Model> getMeasurementsByCustomerId(int customerId)
            throws ClassNotFoundException, SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid customer."
            );
        }

        return dao.getMeasurementsByCustomerId(customerId);
    }

    // Get Active Tailors
    public List<Model> getActiveTailors()
            throws ClassNotFoundException, SQLException {

        return dao.getActiveTailors();
    }

    // ==========================================
    // TAILOR MANAGEMENT METHODS
    // ==========================================

    // Get All Tailors
    public List<Model> getAllTailors()
            throws ClassNotFoundException, SQLException {

        return dao.getAllTailors();
    }

    // Validate Tailor Details
    private void validateTailorDetails(Model model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "Tailor details are required."
            );
        }

        if (model.getTailorName() == null
                || model.getTailorName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please enter tailor name."
            );
        }

        String phone = model.getPhone();

        if (phone != null && !phone.trim().isEmpty()) {

            if (!phone.trim().matches("[0-9]{10}")) {
                throw new IllegalArgumentException(
                        "Phone number must contain exactly 10 digits."
                );
            }
        }
    }

    // Save New Tailor
    public void saveTailor(Model model)
            throws ClassNotFoundException, SQLException {

        validateTailorDetails(model);

        model.setTailorName(model.getTailorName().trim());

        if (model.getPhone() != null) {
            model.setPhone(model.getPhone().trim());
        }

        dao.saveTailor(model);
    }

    // Update Existing Tailor
    public void updateTailor(Model model)
            throws ClassNotFoundException, SQLException {

        if (model == null || model.getTailorId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid tailor to update."
            );
        }

        validateTailorDetails(model);

        model.setTailorName(model.getTailorName().trim());

        if (model.getPhone() != null) {
            model.setPhone(model.getPhone().trim());
        }

        dao.updateTailor(model);
    }

    // Deactivate Tailor
    public void deactivateTailor(int tailorId)
            throws ClassNotFoundException, SQLException {

        if (tailorId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid tailor to deactivate."
            );
        }

        dao.deactivateTailor(tailorId);
    }

    // Activate Tailor
    public void activateTailor(int tailorId)
            throws ClassNotFoundException, SQLException {

        if (tailorId <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid tailor to activate."
            );
        }

        dao.activateTailor(tailorId);
    }

    // ==========================================
    // TAILORING TASK VALIDATION
    // ==========================================

    // Validate Tailoring Details
    private void validateTailoringDetails(Model model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "Tailoring details are required."
            );
        }

        if (model.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a customer."
            );
        }

        if (model.getOrderId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a tailoring order."
            );
        }

        if (model.getMeasurementId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a measurement."
            );
        }

        if (model.getTailorId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select an active tailor."
            );
        }

        if (model.getGarmentType() == null
                || model.getGarmentType().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select a garment type."
            );
        }

        if (model.getStartDate() == null) {
            throw new IllegalArgumentException(
                    "Please select a start date."
            );
        }

        if (model.getDeliveryDate() == null) {
            throw new IllegalArgumentException(
                    "Please select a delivery date."
            );
        }

        if (model.getDeliveryDate().isBefore(model.getStartDate())) {
            throw new IllegalArgumentException(
                    "Delivery date cannot be before start date."
            );
        }

        if (model.getWorkStatus() == null
                || model.getWorkStatus().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select work status."
            );
        }
    }

    // Save Tailoring Task
    public void saveTailoringTask(Model model)
            throws ClassNotFoundException, SQLException {

        validateTailoringDetails(model);

        dao.saveTailoringTask(model);
    }

    // Update Tailoring Task
    public void updateTailoringTask(Model model)
            throws ClassNotFoundException, SQLException {

        if (model == null || model.getTaskId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid tailoring task."
            );
        }

        validateTailoringDetails(model);

        dao.updateTailoringTask(model);
    }

    // Delete Tailoring Task
    public void deleteTailoringTask(int taskId)
            throws ClassNotFoundException, SQLException {

        if (taskId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid task ID."
            );
        }

        dao.deleteTailoringTask(taskId);
    }
}
