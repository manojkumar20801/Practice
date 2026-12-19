/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML2.java to edit this template
 */
package tableview;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.ObservableList;
import javafx.collections.*;
import java.sql.*;
import javafx.collections.FXCollections;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 *
 * @author BHARANI
 */
public class FXMLDocumentController implements Initializable {
    
    private Label label;
    @FXML
    private TableView<Model> view;
    @FXML
    private TableColumn<Model, String> uname;
    @FXML
    private TableColumn<Model, String> upass;
    @FXML
    private TableColumn<Model, Integer> uage;
    @FXML
    private TextField name;
    @FXML
    private TextField ages;
    @FXML
    private PasswordField pass;
    

    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        uname.setCellValueFactory(new PropertyValueFactory<>("uname"));
        upass.setCellValueFactory(new PropertyValueFactory<>("upass"));
        uage.setCellValueFactory(new PropertyValueFactory<>("uage"));
          

    }    

    @FXML
    private void insert(ActionEvent event) throws ClassNotFoundException, SQLException {
        
        String names=name.getText();
        String passss=pass.getText();
        int agess=Integer.parseInt(ages.getText());
        
        Model m=new Model();
        m.setUname(names);
        m.setUpass(passss);
        m.setUage(agess);
        Service s=new Service();
        s.insert(m);
        
        
  
        Dao d=new Dao();
        ObservableList<Model> ob=d.view();
        view.setItems(ob);

      
    }
    
}
