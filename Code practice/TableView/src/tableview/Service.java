/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tableview;

import java.sql.SQLException;

/**
 *
 * @author BHARANI
 */
public class Service {
    
    
    public void insert(Model m) throws ClassNotFoundException, SQLException
    {
    
  Dao d=new Dao();
  d.insert(m);
    
    
    }
}
