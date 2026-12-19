
package Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


public class Dao {

    public ObservableList<Model> view()throws ClassNotFoundException, SQLException 
    {

        ObservableList<Model> obj =FXCollections.observableArrayList();

        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM customers";

        PreparedStatement ps = con.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Model m = new Model();

            m.setCustomerId(rs.getInt("customer_id"));
            m.setCustomerName(rs.getString("customer_name"));
            m.setPhone(rs.getString("phone"));
            m.setEmail(rs.getString("email"));
            m.setAddress(rs.getString("address"));

            obj.add(m);
        }

        rs.close();
        ps.close();
        con.close();

        return obj;
    }
    
    
     public int insert(Model m)throws ClassNotFoundException, SQLException 
     {
         Connection con = DBConnection.getConnection();
         String sql = "INSERT INTO customers "+"(customer_name, phone, email, address) "+"VALUES (?, ?, ?, ?)";
         
         PreparedStatement ps = con.prepareStatement(sql);
         
         ps.setString(1, m.getCustomerName());
         ps.setString(2, m.getPhone());
         ps.setString(3, m.getEmail());
         ps.setString(4, m.getAddress());

         int result = ps.executeUpdate();
         
         ps.close();
         con.close();

         return result;
     }
     
     
    public int update(Model m)throws ClassNotFoundException, SQLException {

        Connection con = DBConnection.getConnection();

        String sql = "UPDATE customers SET "+"customer_name = ?, "+"phone = ?, "+"email = ?, "+"address = ? "+"WHERE customer_id = ?";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, m.getCustomerName());
        ps.setString(2, m.getPhone());
        ps.setString(3, m.getEmail());
        ps.setString(4, m.getAddress());
        ps.setInt(5, m.getCustomerId());

        int result = ps.executeUpdate();

        ps.close();
        con.close();

        return result;
    }
    
    public int delete(int customerId)throws ClassNotFoundException, SQLException {

        Connection con = DBConnection.getConnection();

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, customerId);

        int result = ps.executeUpdate();

        ps.close();
        con.close();

        return result;
    }
    
    
    public ObservableList<Model> search(String keyword)throws ClassNotFoundException, SQLException {

        ObservableList<Model> obj =FXCollections.observableArrayList();

        Connection con = DBConnection.getConnection();

        String sql = "SELECT * FROM customers "+"WHERE customer_name ILIKE ? "+"OR phone LIKE ?";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Model m = new Model();

            m.setCustomerId(rs.getInt("customer_id"));
            m.setCustomerName(rs.getString("customer_name"));
            m.setPhone(rs.getString("phone"));
            m.setEmail(rs.getString("email"));
            m.setAddress(rs.getString("address"));

            obj.add(m);
        }

        rs.close();
        ps.close();
        con.close();

        return obj;
    }

    



}


