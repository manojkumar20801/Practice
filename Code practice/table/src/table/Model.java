
package table;


public class Model {
    
    
    private String name;
    private String passs;

    public Model(String name, String pass) {
        this.name = name;
        this.passs = pass;
    }

    public Model() {
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
    }

    public String getPass() {
        return passs;
    }

    public void setPass(String pass) {
        this.passs = pass;
    }
    
}
