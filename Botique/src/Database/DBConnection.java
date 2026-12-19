
package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection()
            throws ClassNotFoundException, SQLException {

        Class.forName("org.postgresql.Driver");

        return DriverManager.getConnection(
            "jdbc:postgresql://localhost:5432/AvanthiAadhi",
            "postgres",
            "Manoj2001"
        );
    }
}
