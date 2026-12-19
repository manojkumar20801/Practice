
package Connect;

import java.sql.*;


public class Connection {
    
    public static Connection getconnection() throws ClassNotFoundException
    {
        Class.forName("org.potgresql.Driver");
        Connection con=DriverManager.getConnection("jdbc:postgresql://local host:5432/data","postgres","Manoj2001");
        
        
    }
            
    
}
