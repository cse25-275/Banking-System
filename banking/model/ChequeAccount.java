package banking.model;

import java.math.BigDecimal;

// For people who work (salary account). The customer must give employer details.
// Deposits and withdrawals of any amount are allowed. No interest.
public class ChequeAccount extends Account {

    private Employer employer;

    public ChequeAccount(String accountNumber, String branch, Customer owner, Employer employer) {
        super(accountNumber, branch, owner);
        if (employer == null) {
            throw new IllegalArgumentException("A cheque account needs employer details.");
        }
        this.employer = employer;
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        if (amount.signum() <= 0 || amount.compareTo(getBalance()) > 0) {
            return false;
        }
        setBalance(getBalance().subtract(amount));
        recordTransaction(TransactionType.WITHDRAWAL, amount, "Withdrawal");
        return true;
    }

    @Override
    public String getAccountType() {
        return "Cheque";
    }

    public Employer getEmployer() {
        return employer;
    }
}
