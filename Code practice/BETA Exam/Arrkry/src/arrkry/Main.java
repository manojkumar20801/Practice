
package arrkry;

import java.util.Scanner;


public class Main {
    
    
     boolean isPresent(int[] arr, int key)
         {
             for(int i=0;i<arr.length;i++)
             {
                 if(arr[i]==key)
                 {
                     return true;
                 }
             }
             return false;
         }


    public static void main(String[] args) 
    {
        Scanner s=new Scanner(System.in);
        int ar[]={5,8,12,20};
        System.out.println("Enter the key to find:");
        int k=s.nextInt();
        Main m=new Main();
        boolean res=m.isPresent(ar, k);
        if(res==true)
        {
            System.out.println("Found");
        }
        else
        {
            System.out.println("Not Found");
        }
        
    }
    
}
