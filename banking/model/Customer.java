package banking.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

// A bank customer. One customer can have many accounts.
public class Customer {

    private String customerId;
    private String firstName;
    private String surname;
    private String address;
    private String phone;
    private String email;
    private String username;
    private String passwordHash;                              // we never store the real password
    private List<Account> accounts = new ArrayList<>();       // the accounts this customer holds

    public Customer(String customerId, String firstName, String surname, String address,
                    String phone, String email, String username, String password) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.username = username;
        this.passwordHash = hash(password);
    }

    // Login check: hash what the user typed and compare it with the stored hash.
    public boolean authenticate(String password) {
        return passwordHash.equals(hash(password));
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public String getFullName() {
        return firstName + " " + surname;
    }

    // Turns a password into scrambled text (SHA-256) so the real password is not stored.
    private String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 is not available");
        }
    }

    // ---- getters and setters ----

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // Used when a customer is loaded from the database: it already has a hash, so we keep it.
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
