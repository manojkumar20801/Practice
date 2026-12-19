
package javafxapplication1;
import java.sql.*;

public class Dao {
    public void insert(String name) throws ClassNotFoundException, SQLException
    {
        Class.forName("org.postgresql.Driver");
        Connection c=DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres","postgres","Rajesh@2026");
        PreparedStatement ps=c.prepareStatement("insert into details1 values (?)");
        ps.setString(1, name);
        ps.executeUpdate();
    }
    
    
    public int view() throws ClassNotFoundException, SQLException
    {
        int res=0;
         Class.forName("org.postgresql.Driver");
        Connection c=DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres","postgres","Rajesh@2026");
   PreparedStatement ps= c.prepareStatement("select count(name) from details1");
   ResultSet rs=ps.executeQuery();

   while(rs.next())
   {
           res=rs.getInt(1);
   }
    return res;
    }
    
}
