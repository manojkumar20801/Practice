
package Measurements;

import Database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class Dao {

    // Save optional measurement:
    // 0.0 means the field was left empty.
    private void setOptionalMeasurement(
            PreparedStatement pst, int index, double value)
            throws SQLException {

        if (value > 0) {
            pst.setDouble(index, value);
        } else {
            pst.setNull(index, Types.NUMERIC);
        }
    }

    // Add Measurement
    public void addMeasurement(Model model)
            throws SQLException, ClassNotFoundException {

        String sql = "INSERT INTO measurements "
                + "(customer_id, measurement_date, bust, waist, hip, "
                + "shoulder, sleeve, armhole, neck, length, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, model.getCustomerId());
            pst.setDate(2, Date.valueOf(model.getMeasurementDate()));

            setOptionalMeasurement(pst, 3, model.getBust());
            setOptionalMeasurement(pst, 4, model.getWaist());
            setOptionalMeasurement(pst, 5, model.getHip());
            setOptionalMeasurement(pst, 6, model.getShoulder());
            setOptionalMeasurement(pst, 7, model.getSleeve());
            setOptionalMeasurement(pst, 8, model.getArmhole());
            setOptionalMeasurement(pst, 9, model.getNeck());
            setOptionalMeasurement(pst, 10, model.getLength());

            pst.setString(11, model.getNotes());

            pst.executeUpdate();
        }
    }

    // Get All Measurements
    public List<Model> getAllMeasurements()
            throws SQLException, ClassNotFoundException {

        List<Model> list = new ArrayList<>();

        String sql = "SELECT m.*, c.customer_name "
                + "FROM measurements m "
                + "JOIN customers c ON m.customer_id = c.customer_id "
                + "ORDER BY m.measurement_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }

        return list;
    }

    // Get Measurement By ID
    public Model getMeasurementById(int id)
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT m.*, c.customer_name "
                + "FROM measurements m "
                + "JOIN customers c ON m.customer_id = c.customer_id "
                + "WHERE m.measurement_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    // Update Measurement
    public void updateMeasurement(Model model)
            throws SQLException, ClassNotFoundException {

        String sql = "UPDATE measurements SET customer_id=?, "
                + "measurement_date=?, bust=?, waist=?, hip=?, "
                + "shoulder=?, sleeve=?, armhole=?, neck=?, length=?, notes=? "
                + "WHERE measurement_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, model.getCustomerId());
            pst.setDate(2, Date.valueOf(model.getMeasurementDate()));

            setOptionalMeasurement(pst, 3, model.getBust());
            setOptionalMeasurement(pst, 4, model.getWaist());
            setOptionalMeasurement(pst, 5, model.getHip());
            setOptionalMeasurement(pst, 6, model.getShoulder());
            setOptionalMeasurement(pst, 7, model.getSleeve());
            setOptionalMeasurement(pst, 8, model.getArmhole());
            setOptionalMeasurement(pst, 9, model.getNeck());
            setOptionalMeasurement(pst, 10, model.getLength());

            pst.setString(11, model.getNotes());
            pst.setInt(12, model.getMeasurementId());

            int rows = pst.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Measurement record not found.");
            }
        }
    }

    // Delete Measurement
    public void deleteMeasurement(int id)
            throws SQLException, ClassNotFoundException {

        String sql = "DELETE FROM measurements WHERE measurement_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);

            try {
                int rows = pst.executeUpdate();

                if (rows == 0) {
                    throw new SQLException("Measurement record not found.");
                }

            } catch (SQLException ex) {

                // PostgreSQL foreign key violation
                if ("23503".equals(ex.getSQLState())) {
                    throw new SQLException(
                            "This measurement is already linked to a "
                            + "tailoring task and cannot be deleted.",
                            ex
                    );
                }

                throw ex;
            }
        }
    }

    // Search Measurements
    public List<Model> searchMeasurements(String keyword)
            throws SQLException, ClassNotFoundException {

        List<Model> list = new ArrayList<>();

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim();

        String sql = "SELECT m.*, c.customer_name "
                + "FROM measurements m "
                + "JOIN customers c ON m.customer_id = c.customer_id "
                + "WHERE LOWER(c.customer_name) LIKE LOWER(?) "
                + "OR CAST(m.measurement_id AS TEXT) LIKE ? "
                + "ORDER BY m.measurement_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }

        return list;
    }

    // ResultSet Mapping
    private Model mapResultSet(ResultSet rs) throws SQLException {

        Model model = new Model();

        model.setMeasurementId(rs.getInt("measurement_id"));
        model.setCustomerId(rs.getInt("customer_id"));
        model.setCustomerName(rs.getString("customer_name"));

        Date date = rs.getDate("measurement_date");

        if (date != null) {
            model.setMeasurementDate(date.toLocalDate());
        }

        model.setBust(rs.getDouble("bust"));
        model.setWaist(rs.getDouble("waist"));
        model.setHip(rs.getDouble("hip"));
        model.setShoulder(rs.getDouble("shoulder"));
        model.setSleeve(rs.getDouble("sleeve"));
        model.setArmhole(rs.getDouble("armhole"));
        model.setNeck(rs.getDouble("neck"));
        model.setLength(rs.getDouble("length"));
        model.setNotes(rs.getString("notes"));

        return model;
    }
}
