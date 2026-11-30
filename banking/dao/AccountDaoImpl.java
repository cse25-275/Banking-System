package banking.dao;

import banking.model.Account;
import banking.model.ChequeAccount;
import banking.model.Customer;
import banking.model.Employer;
import banking.model.InvestmentAccount;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import banking.model.TransactionType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// All the SQL for the accounts, employers and transactions tables lives here.
public class AccountDaoImpl implements AccountDao {

    // Account columns plus the employer's details (empty for Savings / Investment).
    private static final String SELECT_ACCOUNT =
            "SELECT a.account_number, a.account_type, a.branch, a.balance, a.date_opened, a.customer_id, "
          + "e.company_name, e.company_address "
          + "FROM accounts a LEFT JOIN employers e ON a.employer_id = e.employer_id ";

    // ---------- Create ----------
    // Saves the account (and its employer and transactions) in ONE database transaction:
    // either everything is saved, or nothing is (the ACID idea from the lecture).
    @Override
    public void save(Account account) {
        try (Connection con = DbConnector.getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer employerId = null;
                if (account instanceof ChequeAccount) {
                    employerId = insertEmployer(con, ((ChequeAccount) account).getEmployer());
                }
                String sql = "INSERT INTO accounts (account_number, account_type, branch, balance, "
                           + "date_opened, customer_id, employer_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, account.getAccountNumber());
                    ps.setString(2, account.getAccountType().toUpperCase());
                    ps.setString(3, account.getBranch());
                    ps.setBigDecimal(4, account.getBalance());
                    ps.setDate(5, Date.valueOf(account.getDateOpened()));
                    ps.setString(6, account.getOwner().getCustomerId());
                    if (employerId == null) {
                        ps.setNull(7, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(7, employerId);
                    }
                    ps.executeUpdate();
                }
                insertNewTransactions(con, account);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not save account: " + e.getMessage(), e);
        }
    }

    // ---------- Read ----------
    @Override
    public Optional<Account> findById(String accountNumber) {
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACCOUNT + "WHERE a.account_number = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer owner = new CustomerDaoImpl().findById(rs.getString("customer_id")).orElse(null);
                    return Optional.of(mapRowToAccount(con, rs, owner));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read account: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Account> findByCustomer(Customer owner) {
        List<Account> list = new ArrayList<>();
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_ACCOUNT + "WHERE a.customer_id = ? ORDER BY a.account_number")) {
            ps.setString(1, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAccount(con, rs, owner));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read accounts: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        for (Customer c : new CustomerDaoImpl().findAll()) {
            list.addAll(findByCustomer(c));
        }
        return list;
    }

    @Override
    public int count() {
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM accounts");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Could not count accounts: " + e.getMessage(), e);
        }
    }

    // ---------- Update ----------
    // Saves the new balance and any transactions that are not in the database yet.
    @Override
    public void update(Account account) {
        try (Connection con = DbConnector.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE accounts SET balance = ?, branch = ? WHERE account_number = ?")) {
                    ps.setBigDecimal(1, account.getBalance());
                    ps.setString(2, account.getBranch());
                    ps.setString(3, account.getAccountNumber());
                    ps.executeUpdate();
                }
                insertNewTransactions(con, account);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not update account: " + e.getMessage(), e);
        }
    }

    // ---------- Delete ----------
    @Override
    public void deleteById(String accountNumber) {
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();   // its transactions are deleted too (CASCADE)
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete account: " + e.getMessage(), e);
        }
    }

    // ---------- helpers ----------

    // Inserts the employer and returns the id the database generated for it.
    private Integer insertEmployer(Connection con, Employer employer) throws SQLException {
        String sql = "INSERT INTO employers (company_name, company_address) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, employer.getCompanyName());
            ps.setString(2, employer.getCompanyAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // The account object has all its transactions. Count how many are already in the
    // database and insert only the ones after that.
    private void insertNewTransactions(Connection con, Account account) throws SQLException {
        int saved = 0;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM transactions WHERE account_number = ?")) {
            ps.setString(1, account.getAccountNumber());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                saved = rs.getInt(1);
            }
        }
        List<Transaction> all = account.getTransactions();
        String sql = "INSERT INTO transactions (account_number, type, amount, description, "
                   + "balance_after, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = saved; i < all.size(); i++) {
                Transaction t = all.get(i);
                ps.setString(1, account.getAccountNumber());
                ps.setString(2, t.getType().name());
                ps.setBigDecimal(3, t.getAmount());
                ps.setString(4, t.getDescription());
                ps.setBigDecimal(5, t.getBalanceAfter());
                ps.setTimestamp(6, Timestamp.valueOf(t.getTimestamp()));
                ps.executeUpdate();
            }
        }
    }

    // Turns one row into a SavingsAccount, InvestmentAccount or ChequeAccount.
    private Account mapRowToAccount(Connection con, ResultSet rs, Customer owner) throws SQLException {
        String number = rs.getString("account_number");
        String type = rs.getString("account_type");
        String branch = rs.getString("branch");

        Account account;
        if (type.equals("SAVINGS")) {
            account = new SavingsAccount(number, branch, owner);
        } else if (type.equals("INVESTMENT")) {
            // the constructor needs the minimum deposit; restore() below puts the real values back
            account = new InvestmentAccount(number, branch, owner, new BigDecimal("500.00"));
        } else {
            account = new ChequeAccount(number, branch, owner,
                    new Employer(rs.getString("company_name"), rs.getString("company_address")));
        }
        account.restore(rs.getBigDecimal("balance"), rs.getDate("date_opened").toLocalDate(),
                loadTransactions(con, number));
        return account;
    }

    private List<Transaction> loadTransactions(Connection con, String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT transaction_id, type, amount, description, balance_after, created_at "
                   + "FROM transactions WHERE account_number = ? ORDER BY transaction_id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            "T" + rs.getInt("transaction_id"),
                            TransactionType.valueOf(rs.getString("type")),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("description"),
                            rs.getBigDecimal("balance_after")));
                }
            }
        }
        return list;
    }
}
