package banking.model;

// A problem the user can fix, for example a wrong password or an amount that is too big.
// The message can be shown on the screen.
public class BankingException extends RuntimeException {

    public BankingException(String message) {
        super(message);
    }
}
