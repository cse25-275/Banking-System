package banking.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Run this once to check the database works. */
public class TestDb {
    public static void main(String[] args) throws Exception {
        DbConnector.createTables();
        try (Connection con = DbConnector.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT table_name FROM information_schema.tables WHERE table_schema = 'PUBLIC'")) {
            System.out.println("Connected! Tables in the database:");
            while (rs.next()) {
                System.out.println(" - " + rs.getString("table_name"));
            }
        }
    }
}
