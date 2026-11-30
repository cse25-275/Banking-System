package banking.dao;

import banking.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// All the SQL for the customers table lives here (nowhere else).
public class CustomerDaoImpl implements CustomerDao {

    private static final String COLUMNS =
            "customer_id, first_name, last_name, email, phone, address, username, password_hash";

    @Override
    public void save(Customer c) {
        String sql = "INSERT INTO customers (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getPhone());
            ps.setString(6, c.getAddress());
            ps.setString(7, c.getUsername());
            ps.setString(8, c.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save customer: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Customer> findById(String id) {
        return findOne("SELECT " + COLUMNS + " FROM customers WHERE customer_id = ?", id);
    }

    @Override
    public Optional<Customer> findByUsername(String username) {
        return findOne("SELECT " + COLUMNS + " FROM customers WHERE username = ?", username);
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT " + COLUMNS + " FROM customers ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToCustomer(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read customers: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Customer c) {
        String sql = "UPDATE customers SET first_name = ?, last_name = ?, email = ?, phone = ?, "
                   + "address = ?, username = ?, password_hash = ? WHERE customer_id = ?";
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getUsername());
            ps.setString(7, c.getPasswordHash());
            ps.setString(8, c.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not update customer: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();   // the customer's accounts and transactions are deleted too (CASCADE)
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete customer: " + e.getMessage(), e);
        }
    }

    // ---- helpers ----

    private Optional<Customer> findOne(String sql, String value) {
        try (Connection con = DbConnector.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToCustomer(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read customer: " + e.getMessage(), e);
        }
    }

    // Turns one row of the table into a Customer object.
    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer(
                rs.getString("customer_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("username"),
                "temporary");                       // replaced by the saved hash on the next line
        c.setPasswordHash(rs.getString("password_hash"));
        return c;
    }
}
