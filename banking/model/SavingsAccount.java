package banking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// "extends Account" = a SavingsAccount IS an Account (inheritance).
// "implements InterestBearing" = it must have the three interest methods.
// Rules: pays 0.05% interest per month, does NOT allow withdrawals.
public class SavingsAccount extends Account implements InterestBearing {

    private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.0005");   // 0.05%

    public SavingsAccount(String accountNumber, String branch, Customer owner) {
        super(accountNumber, branch, owner);   // let Account do the common setup
    }

    @Override
    public boolean withdraw(BigDecimal amount) {
        return false;   // savings accounts never allow withdrawals
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public BigDecimal getMonthlyRate() {
        return MONTHLY_RATE;
    }

    @Override
    public BigDecimal calculateInterest() {
        // interest = balance x rate, rounded to 2 decimal places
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
