
package Settings;

import java.sql.SQLException;

public class Service {

    private final Dao dao = new Dao();

    // SAVE SETTINGS
    public void saveSettings(Model model)
            throws SQLException, ClassNotFoundException {

        if (model == null) {
            throw new IllegalArgumentException(
                "Settings details cannot be empty."
            );
        }

        if (model.getBoutiqueName() == null
                || model.getBoutiqueName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Boutique name is required."
            );
        }

        if (model.getDeliveryDays() < 0) {
            throw new IllegalArgumentException(
                "Delivery days cannot be negative."
            );
        }

        if (model.getLowStockLevel() < 0) {
            throw new IllegalArgumentException(
                "Low stock level cannot be negative."
            );
        }

        dao.saveSettings(model);
    }

    // GET SETTINGS
    public Model getSettings()
            throws SQLException, ClassNotFoundException {

        return dao.getSettings();
    }

    // RESET SETTINGS
    public void resetSettings()
            throws SQLException, ClassNotFoundException {

        dao.resetSettings();
    }
}
