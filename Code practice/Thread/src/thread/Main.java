
package thread;


public class Main {

 
    public static void main(String[] args) throws InterruptedException 
    {
      /*  for(int i=1;i<=5;i++)
        {
            System.out.println(i);
            Thread.sleep(1000);
        }
        */
        
         Mypg t1 = new Mypg("Thread 1");
        Mypg t2 = new Mypg("Thread 2");

        t1.start();
        t2.start();
      
    }
    
}
