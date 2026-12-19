
package Settings;

import Database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Dao {

    // SAVE OR UPDATE SETTINGS
    public void saveSettings(Model model)
            throws SQLException, ClassNotFoundException {

        String sql =
            "INSERT INTO boutique_settings "
            + "(setting_id, boutique_name, contact_number, "
            + "email_address, address, gst_number, business_type, "
            + "delivery_days, order_status, payment_method, "
            + "low_stock_level, theme) "
            + "VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT (setting_id) DO UPDATE SET "
            + "boutique_name = EXCLUDED.boutique_name, "
            + "contact_number = EXCLUDED.contact_number, "
            + "email_address = EXCLUDED.email_address, "
            + "address = EXCLUDED.address, "
            + "gst_number = EXCLUDED.gst_number, "
            + "business_type = EXCLUDED.business_type, "
            + "delivery_days = EXCLUDED.delivery_days, "
            + "order_status = EXCLUDED.order_status, "
            + "payment_method = EXCLUDED.payment_method, "
            + "low_stock_level = EXCLUDED.low_stock_level, "
            + "theme = EXCLUDED.theme";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, model.getBoutiqueName());
            pst.setString(2, model.getContactNumber());
            pst.setString(3, model.getEmailAddress());
            pst.setString(4, model.getAddress());
            pst.setString(5, model.getGstNumber());
            pst.setString(6, model.getBusinessType());
            pst.setInt(7, model.getDeliveryDays());
            pst.setString(8, model.getOrderStatus());
            pst.setString(9, model.getPaymentMethod());
            pst.setInt(10, model.getLowStockLevel());
            pst.setString(11, model.getTheme());

            pst.executeUpdate();
        }
    }

    // GET SETTINGS
    public Model getSettings()
            throws SQLException, ClassNotFoundException {

        String sql =
            "SELECT * FROM boutique_settings "
            + "WHERE setting_id = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                Model model = new Model();

                model.setBoutiqueName(rs.getString("boutique_name"));
                model.setContactNumber(rs.getString("contact_number"));
                model.setEmailAddress(rs.getString("email_address"));
                model.setAddress(rs.getString("address"));
                model.setGstNumber(rs.getString("gst_number"));
                model.setBusinessType(rs.getString("business_type"));
                model.setDeliveryDays(rs.getInt("delivery_days"));
                model.setOrderStatus(rs.getString("order_status"));
                model.setPaymentMethod(rs.getString("payment_method"));
                model.setLowStockLevel(rs.getInt("low_stock_level"));
                model.setTheme(rs.getString("theme"));

                return model;
            }
        }

        return null;
    }

    // RESET SETTINGS
    public void resetSettings()
            throws SQLException, ClassNotFoundException {

        String sql =
            "DELETE FROM boutique_settings "
            + "WHERE setting_id = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.executeUpdate();
        }
    }
}
