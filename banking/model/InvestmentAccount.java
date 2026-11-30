package banking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Rules: pays 5% interest per month, allows deposits and withdrawals,
// and can only be opened with at least BWP500.00.
public class InvestmentAccount extends Account implements InterestBearing {

    private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.05");               // 5%
    private static final BigDecimal MIN_OPENING_DEPOSIT = new BigDecimal("500.00");

    public InvestmentAccount(String accountNumber, String branch, Customer owner,
                             BigDecimal openingDeposit) {
        super(accountNumber, branch, owner);
        if (openingDeposit.compareTo(MIN_OPENING_DEPOSIT) < 0) {   // less than 500?
            throw new IllegalArgumentException("Opening deposit must be at least BWP500.00");
        }
        deposit(openingDeposit, "Opening deposit");
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        // refuse if the amount is zero/negative or more than the balance
        if (amount.signum() <= 0 || amount.compareTo(getBalance()) > 0) {
            return false;
        }
        setBalance(getBalance().subtract(amount));
        recordTransaction(TransactionType.WITHDRAWAL, amount, "Withdrawal");
        return true;
    }

    @Override
    public String getAccountType() {
        return "Investment";
    }

    @Override
    public BigDecimal getMonthlyRate() {
        return MONTHLY_RATE;
    }

    @Override
    public BigDecimal calculateInterest() {
        return getBalance().multiply(MONTHLY_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void payInterest() {
        BigDecimal interest = calculateInterest();
        if (interest.signum() > 0) {
            setBalance(getBalance().add(interest));
            recordTransaction(TransactionType.INTEREST, interest, "Monthly interest");
        }
    }
}
