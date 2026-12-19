
package Customer;
import java.sql.SQLException;
import java.util.Scanner;

public class Controller {
     Scanner sc=new Scanner(System.in);
        Scanner se=new Scanner(System.in);

    
    public void insert() throws ClassNotFoundException, SQLException
    {
       
        System.out.print("enter the student id :");
        int id=sc.nextInt();
         System.out.print("enter the student name :");
        String name=se.nextLine();
         System.out.print("enter the student age :");
        int age=sc.nextInt();
        
        
        Model m=new Model(id, name, age);
        
        Service s=new Service();
        
        s.insert(m);
    
    
    
    }
    
    
    public void delete() throws ClassNotFoundException, SQLException
    {
        System.out.print("enter the id");
        int id=sc.nextInt();
        Model m=new Model();
        m.setId(id);
        Service s=new Service();
        
        s.delete(m);
        
    
    }
    
    
}
