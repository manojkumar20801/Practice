/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Customer;

import java.sql.SQLException;

/**
 *
 * @author moham
 */
public class Service {
    
    
    public void insert(Model mo) throws ClassNotFoundException, SQLException
    {
    Dao d=new Dao();
    if(mo.getAge()>18)
    {
    d.insert(mo);
    }
    else
    {
        System.out.println("not instertd");
    }
    
    }
    
    
    public void delete(Model m) throws ClassNotFoundException, SQLException
    {
    Dao d=new Dao();
    d.delete(m);
    }
}
