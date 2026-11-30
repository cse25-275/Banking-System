package banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// "abstract" means you can never write  new Account(...).
// You must create a SavingsAccount, InvestmentAccount or ChequeAccount instead.
// Account holds everything the three types have in common.
public abstract class Account {

    private String accountNumber;
    private BigDecimal balance;
    private String branch;
    private LocalDate dateOpened;
    private Customer owner;
    private List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, String branch, Customer owner) {
        // An account cannot exist without a customer who holds it.
        if (owner == null) {
            throw new IllegalArgumentException("An account must have an owner.");
        }
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.owner = owner;
        this.balance = BigDecimal.ZERO;      // new accounts start empty
        this.dateOpened = LocalDate.now();   // today
    }

    // ---- two deposit methods with the same name: this is "overloading" ----

    public void deposit(BigDecimal amount) {
        deposit(amount, "Deposit");
    }

    public void deposit(BigDecimal amount, String note) {
        if (amount.signum() <= 0) {          // signum() is 1, 0 or -1
            throw new IllegalArgumentException("Deposit must be more than zero.");
        }
        balance = balance.add(amount);
        recordTransaction(TransactionType.DEPOSIT, amount, note);
    }

    // No body here: every account type decides for itself how withdraw works.
    // Returns true if the withdrawal happened, false if it was refused.
    public abstract boolean withdraw(BigDecimal amount);

    public abstract String getAccountType();

    public BigDecimal getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    // "protected" = only Account and its child classes can use these.
    protected void setBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    protected void recordTransaction(TransactionType type, BigDecimal amount, String note) {
        Transaction t = new Transaction(type, amount, note, balance);
        transactions.add(t);
    }

    // Used when an account is loaded from the database: put back the saved balance,
    // opening date and transactions (instead of the "new account" values).
    public void restore(BigDecimal savedBalance, LocalDate savedDateOpened, List<Transaction> savedTransactions) {
        this.balance = savedBalance;
        this.dateOpened = savedDateOpened;
        this.transactions = new ArrayList<>(savedTransactions);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getBranch() {
        return branch;
    }

    public LocalDate getDateOpened() {
        return dateOpened;
    }

    public Customer getOwner() {
        return owner;
    }

    @Override
    public String toString() {
        return getAccountType() + " " + accountNumber + " balance: " + balance;
    }
}
