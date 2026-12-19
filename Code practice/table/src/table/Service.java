
package table;

import java.sql.SQLException;


public class Service {
    
    
    public void insert(Model m) throws ClassNotFoundException, SQLException
    {
    
  Dao d=new Dao();
  d.insert(m);
    
    
    }
}
