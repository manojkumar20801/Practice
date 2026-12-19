
package Measurements;

import java.sql.SQLException;
import java.util.List;

public class Service {

    private final Dao dao = new Dao();

    // Validate Measurement
    private void validateMeasurement(Model model) {

        if (model == null) {
            throw new IllegalArgumentException(
                    "Measurement details cannot be empty.");
        }

        if (model.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid customer.");
        }

        if (model.getMeasurementDate() == null) {
            throw new IllegalArgumentException(
                    "Please select measurement date.");
        }

        // Optional measurements:
        // Zero means empty. Negative and invalid values are not allowed.
        validateValue("Bust", model.getBust());
        validateValue("Waist", model.getWaist());
        validateValue("Hip", model.getHip());
        validateValue("Shoulder", model.getShoulder());
        validateValue("Sleeve", model.getSleeve());
        validateValue("Armhole", model.getArmhole());
        validateValue("Neck", model.getNeck());
        validateValue("Length", model.getLength());
    }

    private void validateValue(String field, double value) {

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    field + " measurement must be a valid positive value "
                    + "or left empty.");
        }
    }

    // Add Measurement
    public void addMeasurement(Model model)
            throws SQLException, ClassNotFoundException {

        validateMeasurement(model);
        dao.addMeasurement(model);
    }

    // Get All Measurements
    public List<Model> getAllMeasurements()
            throws SQLException, ClassNotFoundException {

        return dao.getAllMeasurements();
    }

    // Get Measurement By ID
    public Model getMeasurementById(int id)
            throws SQLException, ClassNotFoundException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid measurement ID.");
        }

        return dao.getMeasurementById(id);
    }

    // Update Measurement
    public void updateMeasurement(Model model)
            throws SQLException, ClassNotFoundException {

        validateMeasurement(model);

        if (model.getMeasurementId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid measurement ID.");
        }

        dao.updateMeasurement(model);
    }

    // Delete Measurement
    public void deleteMeasurement(int id)
            throws SQLException, ClassNotFoundException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid measurement ID.");
        }

        dao.deleteMeasurement(id);
    }

    // Search Measurements
    public List<Model> searchMeasurements(String keyword)
            throws SQLException, ClassNotFoundException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return dao.getAllMeasurements();
        }

        return dao.searchMeasurements(keyword.trim());
    }
}
