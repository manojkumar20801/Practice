
package chartype;

import java.util.Scanner;


public class Main {
    
     String checkChar(char ch)
     {
         if(ch=='a'|| ch=='A'|| ch=='e'|| ch=='e'|| ch=='i'|| ch=='I'|| ch=='o'|| ch=='O'|| ch=='u'||ch=='U')
         {
             return "vovels";
         }
         else if(ch>='a' && ch<='z' || ch>='A' && ch<='Z')
                 {
                 return "Constant";
                 }
         else if(ch<=0 || ch>=9)
                 {
                 return "Digit";
                 }
         else
                 {
                 return "Special character";
                 }
     }

    public static void main(String[] args)
    {
        Scanner s=new Scanner(System.in);
        System.out.print("Enter the char:");
        char c=s.next().charAt(0);
        Main m=new Main();
        String res=m.checkChar(c);
        System.out.println(res);
    }
    
}
