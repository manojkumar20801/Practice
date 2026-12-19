
package table;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;


public class FXMLDocumentController implements Initializable {
    
    private Label label;
    @FXML
    private TableView<Model> table;
    @FXML
    private TableColumn<Model, String> name;
    @FXML
    private TableColumn<Model, String> pass;
    @FXML
    private TextField uname;
    @FXML
    private PasswordField password;
    

    
    @Override
    public void initialize(URL url, ResourceBundle rb) 
    {
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        pass.setCellValueFactory(new PropertyValueFactory<>("pass"));
        
        
        
        
        
    }    

    @FXML
    private void view(ActionEvent event) throws ClassNotFoundException, SQLException {
        
        String names=uname.getText();
        String pas=password.getText();
        
        Model m=new Model();
        m.setname(names);
        m.setPass(pas);
        
        Service s=new Service();
        s.insert(m);
        
        
         Dao d=new Dao();
        ObservableList<Model> ob=d.view();
        table.setItems(ob);

    }

}


