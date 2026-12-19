
package thread;


public class Mypg extends Thread
{
    private String name;

    Mypg(String name) {
        this.name = name;
    }
    
    @Override
      public void run() 
      {

        for (int i = 1; i <= 5; i++) {

            System.out.println(name + " : " + i);

            try 
            {
                Thread.sleep(5000);
            } 
            catch (InterruptedException e)
            {
                System.out.println(name + " interrupted");
            }
        }
      }

    @Override
    public void start() {
       
    }
}
