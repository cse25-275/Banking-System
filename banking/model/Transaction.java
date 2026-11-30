package banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// One line on a bank statement. It only has getters (no setters),
// because a transaction must never be changed after it happened.
public class Transaction {

    private static int counter = 0;   // shared by all transactions, used to make unique ids

    private String transactionId;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private String description;
    private BigDecimal balanceAfter;

    public Transaction(TransactionType type, BigDecimal amount,
                       String description, BigDecimal balanceAfter) {
        counter++;
        this.transactionId = "T" + counter;
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();   // the time it happened
        this.description = description;
        this.balanceAfter = balanceAfter;
    }

    // Used when a transaction is loaded from the database (keeps its saved id and time).
    public Transaction(String transactionId, TransactionType type, BigDecimal amount,
                       LocalDateTime timestamp, String description, BigDecimal balanceAfter) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
        this.balanceAfter = balanceAfter;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    @Override
    public String toString() {
        return type + " " + amount + " (balance after: " + balanceAfter + ") - " + description;
    }
}
