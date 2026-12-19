package botique;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FXMLDocumentController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberCheckBox;

    @FXML
    private Hyperlink forgotPasswordLink;

    @FXML
    private Button loginButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Controller initialization
    }

    @FXML
private void handleLogin() throws IOException {

    String username = usernameField.getText();
    String password = passwordField.getText();

    if (username.isEmpty() || password.isEmpty()) {

        showAlert(Alert.AlertType.WARNING,
                "Missing Details",
                "Please enter username and password.");

        return;
    }

    if (username.equals("rajesh") && password.equals("123")) {

        showAlert(Alert.AlertType.INFORMATION,
                "Login Successful",
                "Welcome to AvanthiAadhi Boutique!");

        Parent root = FXMLLoader.load(
                getClass().getResource("/dashboard/dash.fxml")
        );

        Stage stage = (Stage) loginButton.getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.setMaximized(true);
        stage.show();

    } else {

        showAlert(Alert.AlertType.ERROR,
                "Login Failed",
                "Invalid username or password.");
    }

    }

    @FXML
    private void handleForgotPassword() {

        showAlert(Alert.AlertType.INFORMATION,
                "Forgot Password",
                "Please contact the administrator to reset your password.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}