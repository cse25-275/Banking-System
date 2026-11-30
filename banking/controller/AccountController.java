package banking.controller;

import banking.dao.AccountDao;
import banking.dao.AccountDaoImpl;
import banking.model.Account;
import banking.model.BankingException;
import banking.model.ChequeAccount;
import banking.model.Customer;
import banking.model.Employer;
import banking.model.InterestBearing;
import banking.model.InvestmentAccount;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

// Sits between the account screen (AccountView) and the model (Customer, Account and its children).
// The screen passes in text typed by the user. This class checks it, calls the model and
// turns problems into messages the user can read.
public class AccountController {

    public static final String SAVINGS = "Savings";
    public static final String INVESTMENT = "Investment";
    public static final String CHEQUE = "Cheque";

    private final AccountDao accountDao = new AccountDaoImpl();   // does all the database work

    public List<Account> getAccounts(Customer customer) {
        return customer.getAccounts();
    }

    public List<Transaction> getTransactions(Account account) {
        return account.getTransactions();
    }

    // Adds up the balance of every account the customer has.
    public BigDecimal getTotalBalance(Customer customer) {
        BigDecimal total = BigDecimal.ZERO;
        for (Account account : customer.getAccounts()) {
            total = total.add(account.getBalance());
        }
        return total;
    }

    // Adds up the balance of all the customer's accounts of one type, e.g. "Savings".
    public BigDecimal getBalanceOfType(Customer customer, String type) {
        BigDecimal total = BigDecimal.ZERO;
        for (Account account : customer.getAccounts()) {
            if (account.getAccountType().equals(type)) {
                total = total.add(account.getBalance());
            }
        }
        return total;
    }

    // Opens a new account. Only the details needed for the chosen type are used:
    // Investment needs an opening deposit, Cheque needs the employer's name and address.
    public Account openAccount(Customer customer, String type, String branch, String depositText,
                               String companyName, String companyAddress) {
        if (type == null) {
            throw new BankingException("Please choose an account type.");
        }
        if (isBlank(branch)) {
            throw new BankingException("Please enter the branch.");
        }
        // next account number = 1001 + how many accounts exist (skip any that are already used)
        int numberValue = 1001 + accountDao.count();
        while (accountDao.findById("SAV-" + numberValue).isPresent()
                || accountDao.findById("INV-" + numberValue).isPresent()
                || accountDao.findById("CHQ-" + numberValue).isPresent()) {
            numberValue++;
        }
        String number = String.valueOf(numberValue);
        Account account;
        try {
            if (type.equals(SAVINGS)) {
                account = new SavingsAccount("SAV-" + number, branch.trim(), customer);
            } else if (type.equals(INVESTMENT)) {
                BigDecimal deposit = parseAmount(depositText);
                account = new InvestmentAccount("INV-" + number, branch.trim(), customer, deposit);
            } else if (type.equals(CHEQUE)) {
                if (isBlank(companyName) || isBlank(companyAddress)) {
                    throw new BankingException("A cheque account needs your company name and address.");
                }
                account = new ChequeAccount("CHQ-" + number, branch.trim(), customer,
                        new Employer(companyName.trim(), companyAddress.trim()));
            } else {
                throw new BankingException("Unknown account type: " + type);
            }
        } catch (IllegalArgumentException e) {
            // the model refused (for example, opening deposit too small): show its message
            throw new BankingException(e.getMessage());
        }
        accountDao.save(account);       // store the new account in the database
        customer.addAccount(account);
        return account;
    }

    public void deposit(Account account, String amountText) {
        BigDecimal amount = parseAmount(amountText);
        account.deposit(amount, "Deposit");
        accountDao.update(account);     // save the new balance and transaction
    }

    public void withdraw(Account account, String amountText) {
        BigDecimal amount = parseAmount(amountText);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new BankingException("Insufficient funds. The balance is BWP" + account.getBalance() + ".");
        }
        // Each account type decides for itself. A Savings account always says no.
        if (!account.withdraw(amount)) {
            throw new BankingException("A " + account.getAccountType() + " account does not allow withdrawals.");
        }
        accountDao.update(account);     // save the new balance and transaction
    }

    // Pays one month of interest on every account that earns it. Returns the total paid.
    public BigDecimal payInterest(Customer customer) {
        BigDecimal total = BigDecimal.ZERO;
        for (Account account : customer.getAccounts()) {
            if (account instanceof InterestBearing) {
                InterestBearing earner = (InterestBearing) account;
                total = total.add(earner.calculateInterest());
                earner.payInterest();
                accountDao.update(account);
            }
        }
        return total;
    }

    // Turns text typed by the user into an amount. It must be a number above zero with at most 2 decimals.
    private BigDecimal parseAmount(String text) {
        if (isBlank(text)) {
            throw new BankingException("Please enter an amount.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new BankingException("'" + text.trim() + "' is not a valid amount.");
        }
        if (amount.signum() <= 0) {
            throw new BankingException("The amount must be more than zero.");
        }
        if (amount.scale() > 2) {
            throw new BankingException("Use at most two decimal places.");
        }
        return amount.setScale(2);
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
