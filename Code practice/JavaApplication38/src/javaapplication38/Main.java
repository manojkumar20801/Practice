
package javaapplication38;

import java.util.Scanner;
import java.util.Arrays;




public class Main {

  
    public static void main(String[] args) {


        Scanner scanner = new Scanner(System.in);

        
        System.out.println("Enter first character set (e.g., {h,a,i}):");
        String input1 = scanner.nextLine();

        
        System.out.println("Enter second character set (e.g., {h,a,i}):");
        String input2 = scanner.nextLine();

       
        char[] array1 = parseToCharArray(input1);
        char[] array2 = parseToCharArray(input2);
        if (Arrays.equals(array1, array2)) {
            System.out.println("Output : Same");
        } else {
            System.out.println("Output : Not Same");
        }
    }

    private static char[] parseToCharArray(String input1) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    }
    

