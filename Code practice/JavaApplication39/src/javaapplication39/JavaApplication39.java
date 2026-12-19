
package javaapplication39;

import java.sql.*;
public class JavaApplication39 {


    
 
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        
        
        Class.forName("org.postgresql.Driver");
        Connection con=DriverManager.getConnection("jdbc:postgresql://localhost:5432/sample","postgres","Manoj2001");
        Statement s=con.createStatement();
        //int rs=s.executeUpdate("insert into details(S_id,s_ame,s_phno) values (1,'manoj',1234569870)");
         //rs=s.executeUpdate("insert into details(S_id,s_ame,s_phno) values (2,'kumar',5478962150)");
        
        int rs = s.executeUpdate("UPDATE details SET s_ame='sound', s_phno=1876543210 WHERE S_id=1");
        if(rs>0)
        {
            System.out.println("data inserted");
        }
        else
        {
            System.out.println("data not inserted");
        }
        
        
    }
    
}
