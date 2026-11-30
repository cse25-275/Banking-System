package banking.controller;

import banking.dao.AccountDao;
import banking.dao.AccountDaoImpl;
import banking.dao.CustomerDao;
import banking.dao.CustomerDaoImpl;
import banking.model.Account;
import banking.model.BankingException;
import banking.model.Customer;
import banking.model.Session;

// Handles logging in and registering. The screen (LoginView) only passes in what the user typed.
// This class checks the input, uses the model and decides what happens.
public class LoginController {

    // The DAOs do all the database work. This class never writes SQL.
    private final CustomerDao customerDao = new CustomerDaoImpl();
    private final AccountDao accountDao = new AccountDaoImpl();

    // Checks the username and password. Returns the customer if they are correct.
    public Customer login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new BankingException("Please enter your username and password.");
        }
        Customer customer = customerDao.findByUsername(username.trim()).orElse(null);
        // Same message for a wrong username and a wrong password, so nobody can guess usernames.
        if (customer == null || !customer.authenticate(password)) {
            throw new BankingException("Invalid username or password.");
        }
        // load this customer's accounts (with their transactions) from the database
        for (Account account : accountDao.findByCustomer(customer)) {
            customer.addAccount(account);
        }
        Session.setCurrentCustomer(customer);   // remember who is logged in
        return customer;
    }

    // Checks every field, then creates and stores a new customer.
    public Customer register(String firstName, String surname, String address, String phone,
                             String email, String username, String password, String confirmPassword) {
        if (isBlank(firstName) || isBlank(surname) || isBlank(address) || isBlank(phone)
                || isBlank(email) || isBlank(username) || isBlank(password)) {
            throw new BankingException("All fields are required.");
        }
        if (!email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new BankingException("Please enter a valid email address.");
        }
        if (!phone.trim().matches("^[+]?[0-9 ]{7,15}$")) {
            throw new BankingException("Phone number must have 7 to 15 digits.");
        }
        if (username.trim().length() < 3) {
            throw new BankingException("Username must be at least 3 characters.");
        }
        if (password.length() < 6) {
            throw new BankingException("Password must be at least 6 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new BankingException("The two passwords do not match.");
        }
        if (customerDao.findByUsername(username.trim()).isPresent()) {
            throw new BankingException("That username is already taken.");
        }
        int number = customerDao.findAll().size() + 1;
        String id = String.format("CUS%04d", number);
        while (customerDao.findById(id).isPresent()) {      // make sure the id is not used
            number++;
            id = String.format("CUS%04d", number);
        }
        Customer customer = new Customer(id, firstName.trim(), surname.trim(), address.trim(),
                phone.trim(), email.trim(), username.trim(), password);
        customerDao.save(customer);     // store it in the database
        return customer;
    }

    public void logout() {
        Session.clear();
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
