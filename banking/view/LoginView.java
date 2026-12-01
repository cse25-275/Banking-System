package banking.view;

import banking.controller.LoginController;
import banking.model.BankingException;
import banking.model.Customer;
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

// FXML controller for login.fxml
public class LoginView {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final LoginController loginController = new LoginController();

    @FXML
    private void onLogin(ActionEvent event) {
        messageLabel.setText("");
        try {
            Customer customer = loginController.login(
                    usernameField.getText(),
                    passwordField.getText()
            );
            openAccountScreen(customer);
        } catch (BankingException e) {
            messageLabel.setText(e.getMessage());
        } catch (IOException e) {
            messageLabel.setText("Could not open the account screen.");
            e.printStackTrace();
        }
    }

    // Opens the Create Account screen.
    @FXML
    private void onRegister(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/register.fxml"));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Banking System - Create Account");
            stage.centerOnScreen();
        } catch (IOException e) {
            messageLabel.setText("Could not open the registration screen.");
            e.printStackTrace();
        }
    }

    // Called by RegisterView after a successful registration: shows a green message.
    public void showSuccess(String message) {
        messageLabel.getStyleClass().remove("error");
        messageLabel.getStyleClass().add("success");
        messageLabel.setText(message);
    }

    private void openAccountScreen(Customer customer) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/account.fxml"));
        Parent root = loader.load();
        AccountView accountView = loader.getController();
        accountView.setCustomer(customer);

        Stage stage = (Stage) usernameField.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Banking System - " + customer.getFullName());
        stage.centerOnScreen();
    }
}
