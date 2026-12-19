
package stringqn;

import java.util.Scanner;


public class Main {
    
    char getLastChar(String str)
    {
        char a=str.charAt(str.length()-1);
        System.out.println(a);
        return a;
        
    }
    
   

    public static void main(String[] args) 
    {
        Scanner s=new Scanner(System.in);
        System.out.print("Enter any word:");
        String S=s.nextLine();
        Main m=new Main();
        m.getLastChar(S);
        
    }
    
}
