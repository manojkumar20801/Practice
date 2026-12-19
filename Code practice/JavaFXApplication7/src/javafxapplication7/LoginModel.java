
package javafxapplication7;


public class LoginModel {
    
    private String uname;
    private String upass;

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
    }

    public String getUpass() {
        return upass;
    }

    public void setUpass(String upass) {
        this.upass = upass;
    }

    public LoginModel() {
    }

    public LoginModel(String uname, String upass) {
        this.uname = uname;
        this.upass = upass;
    }
    
    
}
