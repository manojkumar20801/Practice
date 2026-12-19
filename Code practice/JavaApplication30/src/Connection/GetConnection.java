
package Connection;
import java.sql.*;

public class GetConnection {
    
    
    public static Connection getConnection() throws ClassNotFoundException, SQLException
    {
    Class.forName("org.postgresql.Driver");
   Connection con= DriverManager.getConnection("jdbc:postgresql://localhost:5432/j60","postgres","12345");
    return con;
    }
}
