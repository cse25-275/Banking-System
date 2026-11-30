package banking.model;

import java.math.BigDecimal;

// An interface is a promise: any class that "implements" InterestBearing
// MUST write these three methods. Savings and Investment accounts do this.
public interface InterestBearing {

    BigDecimal getMonthlyRate();      // e.g. 0.05 means 5%

    BigDecimal calculateInterest();   // how much interest is due now

    void payInterest();               // add the interest to the balance
}
