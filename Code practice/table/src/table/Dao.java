
package table;

import java.sql.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Dao 
{
    
     public ObservableList<Model> view() throws ClassNotFoundException, SQLException
     {
         ObservableList<Model> obj=FXCollections.observableArrayList();
      
        Class.forName("org.postgresql.Driver");
        Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/data","postgres","Manoj2001");
        PreparedStatement ps=connection.prepareStatement("select * from users");
        
            ResultSet rs=ps.executeQuery();
            
            while(rs.next())
    {
    
    Model m=new Model();
   
    
    m.setname(rs.getString(1));
    m.setPass(rs.getString(2));
    
    
    obj.add(m);
    }
    
    
    
    return obj;
    }
     
      public void insert(Model m) throws ClassNotFoundException, SQLException
      {
        
          Class.forName("org.postgresql.Driver");
        Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/data","postgres","Manoj2001");
        PreparedStatement ps=connection.prepareStatement("insert into users values (?,?)");
    ps.setString(1, m.getname());
    ps.setString(2, m.getPass());
    ps.executeUpdate();
      }

}
