
package javafxapplication7;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class loginController implements Initializable {
    
    private Label label;
    @FXML
    private TextField uname;
    @FXML
    private PasswordField upass;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        

    }    

    @FXML
    private void login(ActionEvent event) {
    }
    LoginModel lm=new LoginModel();
    public void insert()
    {
        
    }
}
