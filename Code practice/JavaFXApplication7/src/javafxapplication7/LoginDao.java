
package javafxapplication7;

import java.sql.*;

public class LoginDao {
    
    public void connection() throws ClassNotFoundException, SQLException
    {
    
    Class.forName("org.postgresql.Driver");
        Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/sample","postgres","Manoj2001");
        PreparedStatement ps=conn.prepareStatement("select * from data");
        
    }
    
}
