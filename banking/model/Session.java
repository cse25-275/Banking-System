package banking.model;

// Holds the customer who is currently logged in.
// Simple static holder so any part of the app can ask "who is logged in?"
public final class Session {

    private static Customer currentCustomer;

    private Session() {
        // utility class - no instances
    }

    public static void setCurrentCustomer(Customer customer) {
        currentCustomer = customer;
    }

    public static Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public static void clear() {
        currentCustomer = null;
    }

    public static boolean isLoggedIn() {
        return currentCustomer != null;
    }
}
