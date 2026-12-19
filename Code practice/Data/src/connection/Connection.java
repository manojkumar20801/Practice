
package connection;

import java.sql.*;

public class Connection {
    
    Class.forName("org.postgresql.Driver");
    Connection con = DriverManager.getConnection("jdbc:postgresql://localhost:5432/sample","postgres","Manoj2001");
    
}
