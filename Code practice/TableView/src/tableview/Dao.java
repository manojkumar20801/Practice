/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tableview;

import javafx.collections.ObservableList;
import javafx.collections.*;
import java.sql.*;
import javafx.collections.FXCollections;

/**
 *
 * @author BHARANI
 */
public class Dao {
    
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
    m.setUname(rs.getString(1));
    m.setUpass(rs.getString("password"));
    m.setUage(rs.getInt(3));
    
    obj.add(m);
    }
    
    
    
    return obj;
    }
    
    
    
    public void insert(Model m) throws ClassNotFoundException, SQLException
    {
     Class.forName("org.postgresql.Driver");
        Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/data","postgres","Manoj2001");
    PreparedStatement ps=connection.prepareStatement("insert into users values (?,?,?)");
    ps.setString(1, m.getUname());
    ps.setString(2, m.getUpass());
    ps.setInt(3, m.getUage());
    ps.executeUpdate();
    
    }
}
