package banking.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DbConnector - the ONLY class that knows how to connect to the database.
 * (Same idea as the lecturer's DbConnector / DbConnectionFactory.)
 * Every DAO calls DbConnector.getConnection().
 */
public class DbConnector {

    // JDBC URL. H2 creates the file "bankdb.mv.db" in the project folder.
    private static final String URL  = "jdbc:h2:./bankdb";
    private static final String USER = "sa";
    private static final String PASS = "";

    // A new connection each time. Callers close it with try-with-resources.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Creates the tables if they do not exist yet. Call once when the app starts. */
    public static void createTables() {
        String[] sql = {
            "CREATE TABLE IF NOT EXISTS customers ("
          + " customer_id VARCHAR(10) PRIMARY KEY,"
          + " first_name VARCHAR(50) NOT NULL,"
          + " last_name VARCHAR(50) NOT NULL,"
          + " email VARCHAR(100) NOT NULL,"
          + " phone VARCHAR(20) NOT NULL,"
          + " address VARCHAR(150),"
          + " username VARCHAR(30) NOT NULL UNIQUE,"
          + " password_hash VARCHAR(100) NOT NULL)",

            "CREATE TABLE IF NOT EXISTS employers ("
          + " employer_id INT AUTO_INCREMENT PRIMARY KEY,"
          + " company_name VARCHAR(100) NOT NULL,"
          + " company_address VARCHAR(150) NOT NULL)",

            "CREATE TABLE IF NOT EXISTS accounts ("
          + " account_number VARCHAR(20) PRIMARY KEY,"
          + " account_type VARCHAR(12) NOT NULL,"      // SAVINGS / INVESTMENT / CHEQUE
          + " branch VARCHAR(50) NOT NULL,"
          + " balance DECIMAL(12,2) NOT NULL,"
          + " date_opened DATE NOT NULL,"
          + " customer_id VARCHAR(10) NOT NULL,"
          + " employer_id INT,"                        // only used by CHEQUE accounts
          + " FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,"
          + " FOREIGN KEY (employer_id) REFERENCES employers(employer_id))",

            "CREATE TABLE IF NOT EXISTS transactions ("
          + " transaction_id INT AUTO_INCREMENT PRIMARY KEY,"
          + " account_number VARCHAR(20) NOT NULL,"
          + " type VARCHAR(12) NOT NULL,"              // DEPOSIT / WITHDRAWAL / INTEREST
          + " amount DECIMAL(12,2) NOT NULL,"
          + " description VARCHAR(100),"
          + " balance_after DECIMAL(12,2) NOT NULL,"
          + " created_at TIMESTAMP NOT NULL,"
          + " FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE)"
        };

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            for (String s : sql) {
                st.execute(s);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not create tables: " + e.getMessage(), e);
        }
    }
}
