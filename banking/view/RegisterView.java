package banking.view;

import banking.controller.LoginController;
import banking.model.BankingException;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

// FXML controller for register.fxml. It only passes what the user typed to the controller
// and shows the result. All the checking is done in LoginController.register(...).
public class RegisterView {

    @FXML private TextField firstNameField;
    @FXML private TextField surnameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private final LoginController loginController = new LoginController();

    @FXML
    private void onCreate(ActionEvent event) {
        messageLabel.setText("");
        try {
            loginController.register(
                    firstNameField.getText(),
                    surnameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    emailField.getText(),
                    usernameField.getText(),
                    passwordField.getText(),
                    confirmPasswordField.getText());
            // success: go back to the login screen with a friendly message
            openLoginScreen("Account created. You can log in now.");
        } catch (BankingException e) {
            messageLabel.setText(e.getMessage());       // e.g. "That username is already taken."
        } catch (IOException e) {
            messageLabel.setText("Could not open the login screen.");
            e.printStackTrace();
        }
    }

    @FXML
    private void onBack(ActionEvent event) {
        try {
            openLoginScreen(null);
        } catch (IOException e) {
            messageLabel.setText("Could not open the login screen.");
            e.printStackTrace();
        }
    }

    private void openLoginScreen(String message) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent root = loader.load();
        if (message != null) {
            LoginView loginView = loader.getController();
            loginView.showSuccess(message);
        }
        Stage stage = (Stage) messageLabel.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("Banking System");
        stage.centerOnScreen();
    }
}
