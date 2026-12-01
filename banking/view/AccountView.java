package banking.view;

import banking.controller.AccountController;
import banking.controller.LoginController;
import banking.model.Account;
import banking.model.BankingException;
import banking.model.Customer;
import banking.model.Transaction;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

// FXML controller for account.fxml
public class AccountView {

    @FXML private Label totalBalanceLabel;
    @FXML private Label savingsLabel;
    @FXML private Label investmentLabel;
    @FXML private Label chequeLabel;
    @FXML private Label statusLabel;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, String> descriptionColumn;
    @FXML private TableColumn<Transaction, String> amountColumn;
    @FXML private TableColumn<Transaction, String> balanceColumn;

    private Customer customer;
    private final AccountController accountController = new AccountController();
    private final LoginController loginController = new LoginController();
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void setCustomer(Customer customer) {
        this.customer = customer;
        refreshDashboard();
    }

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getTimestamp().format(DATE_FMT)));
        typeColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getType().name()));
        descriptionColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDescription()));
        amountColumn.setCellValueFactory(c ->
                new SimpleStringProperty(formatMoney(c.getValue().getAmount())));
        balanceColumn.setCellValueFactory(c ->
                new SimpleStringProperty(formatMoney(c.getValue().getBalanceAfter())));
    }

    @FXML
    private void onNavClick(ActionEvent event) {
        Button source = (Button) event.getSource();
        String text = source.getText();
        if (customer == null) {
            return;
        }
        switch (text) {
            case "Dashboard" -> {
                refreshDashboard();
                statusLabel.setText("Showing dashboard");
            }
            case "Open Account", "Accounts" -> doOpenAccount();
            case "Deposit" -> doDeposit();
            case "Withdraw" -> doWithdraw();
            case "Transactions" -> {
                showAllTransactions();
                statusLabel.setText("Showing all transactions");
            }
            default -> statusLabel.setText("Unknown action: " + text);
        }
    }

    @FXML
    private void onLogout(ActionEvent event) {
        loginController.logout();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) totalBalanceLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Banking System");
            stage.centerOnScreen();
        } catch (IOException e) {
            statusLabel.setText("Could not return to login.");
            e.printStackTrace();
        }
    }

    // Asks for the details one pop-up at a time, then lets the controller open the account.
    // The controller checks the rules (e.g. Investment needs at least BWP500.00).
    private void doOpenAccount() {
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(AccountController.SAVINGS,
                AccountController.SAVINGS, AccountController.INVESTMENT, AccountController.CHEQUE);
        typeDialog.setTitle("Open Account");
        typeDialog.setHeaderText("Which type of account do you want to open?");
        typeDialog.setContentText("Account type:");
        String type = typeDialog.showAndWait().orElse(null);
        if (type == null) {
            return;
        }
        String branch = askText("Branch", "Branch name");
        if (branch == null) {
            return;
        }
        String deposit = "";
        String companyName = "";
        String companyAddress = "";
        if (type.equals(AccountController.INVESTMENT)) {
            deposit = askAmount("Opening deposit (BWP, minimum 500.00)");
            if (deposit == null) {
                return;
            }
        } else if (type.equals(AccountController.CHEQUE)) {
            companyName = askText("Employer", "Company name");
            if (companyName == null) {
                return;
            }
            companyAddress = askText("Employer", "Company address");
            if (companyAddress == null) {
                return;
            }
        }
        try {
            Account account = accountController.openAccount(
                    customer, type, branch, deposit, companyName, companyAddress);
            refreshDashboard();
            statusLabel.setText("Opened " + account.getAccountType() + " account " + account.getAccountNumber());
        } catch (BankingException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private String askText(String title, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt + ":");
        return dialog.showAndWait().orElse(null);
    }

    private void doDeposit() {
        Account account = chooseAccount("Deposit to which account?");
        if (account == null) {
            return;
        }
        String amount = askAmount("Deposit amount (BWP)");
        if (amount == null) {
            return;
        }
        try {
            accountController.deposit(account, amount);
            refreshDashboard();
            statusLabel.setText("Deposited BWP " + amount + " to " + account.getAccountNumber());
        } catch (BankingException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private void doWithdraw() {
        Account account = chooseAccount("Withdraw from which account?");
        if (account == null) {
            return;
        }
        String amount = askAmount("Withdrawal amount (BWP)");
        if (amount == null) {
            return;
        }
        try {
            accountController.withdraw(account, amount);
            refreshDashboard();
            statusLabel.setText("Withdrew BWP " + amount + " from " + account.getAccountNumber());
        } catch (BankingException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private Account chooseAccount(String title) {
        List<Account> accounts = accountController.getAccounts(customer);
        if (accounts.isEmpty()) {
            statusLabel.setText("You have no accounts yet.");
            return null;
        }
        // Simple choice: use the first account, or let user pick by number in a dialog
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText("Your accounts:");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            sb.append(i + 1).append(") ").append(a.getAccountType())
                    .append(" ").append(a.getAccountNumber())
                    .append(" - BWP ").append(formatMoney(a.getBalance())).append("\n");
        }
        dialog.setContentText(sb + "Enter number (1-" + accounts.size() + "):");
        return dialog.showAndWait()
                .map(s -> {
                    try {
                        int idx = Integer.parseInt(s.trim()) - 1;
                        if (idx >= 0 && idx < accounts.size()) {
                            return accounts.get(idx);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    statusLabel.setText("Invalid account number.");
                    return null;
                })
                .orElse(null);
    }

    private String askAmount(String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(prompt);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt + ":");
        return dialog.showAndWait().orElse(null);
    }

    private void refreshDashboard() {
        if (customer == null) {
            return;
        }
        totalBalanceLabel.setText("BWP " + formatMoney(accountController.getTotalBalance(customer)));
        savingsLabel.setText("BWP " + formatMoney(
                accountController.getBalanceOfType(customer, AccountController.SAVINGS)));
        investmentLabel.setText("BWP " + formatMoney(
                accountController.getBalanceOfType(customer, AccountController.INVESTMENT)));
        chequeLabel.setText("BWP " + formatMoney(
                accountController.getBalanceOfType(customer, AccountController.CHEQUE)));
        showAllTransactions();
    }

    private void showAllTransactions() {
        List<Transaction> all = new ArrayList<>();
        for (Account account : accountController.getAccounts(customer)) {
            all.addAll(accountController.getTransactions(account));
        }
        // newest first
        all.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
        transactionTable.setItems(FXCollections.observableArrayList(all));
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2).toPlainString();
    }
}
