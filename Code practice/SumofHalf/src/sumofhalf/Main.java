
package sumofhalf;

import java.util.Scanner;


public class Main {


    public static void main(String[] args) {
    
        Scanner s=new Scanner(System.in);
        
        int sum=0;
        
        System.out.print("Eneter the char size:");
        int size=s.nextInt();
        
        int arr[]=new int[size];
        
        for(int i=0;i<arr.length;i++)
        {
            System.out.print("Enter the "+(i+1)+" array:");
            arr[i]=s.nextInt();
        }
        
        int len=arr.length/2;
        for(int i=0;i<=len;i++)
        {
            sum+=arr[i];
        }
        
        System.out.println("Sum of half array: "+sum);
        
    }
    
}
