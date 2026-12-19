
package javaapplication42;

import java.util.Scanner;


public class Controller {
    
    Scanner s=new Scanner(System.in);
    Scanner sc=new Scanner(System.in);
    
    public void insert()
    {
        System.out.print("Enter the product id:");
        int id=s.nextInt();
        System.out.println("Enter the product name:");
        String name=sc.nextLine();
    }
    
}
