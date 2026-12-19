/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Customer;

import Connection.GetConnection;
import java.sql.*;

/**
 *
 * @author moham
 */
public class Dao {
    
    
    public void insert(Model mo) throws ClassNotFoundException, SQLException
    {
    Connection c=GetConnection.getConnection();
    PreparedStatement ps=c.prepareStatement("insert into studentdetails values (?,?,?)");
    ps.setInt(1, mo.getId());
    ps.setString(2, mo.getName());
    ps.setInt(3, mo.getAge());
    ps.executeUpdate();
    
    }
    
    
    public void delete(Model mo) throws ClassNotFoundException, SQLException
    {
     Connection c=GetConnection.getConnection();
     PreparedStatement ps=c.prepareStatement("delete from studentdetails where sid = ?");
     
     ps.setInt(1,mo.getId());
     ps.executeUpdate();
    }
}
