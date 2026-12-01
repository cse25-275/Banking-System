package banking.dao;

import banking.model.Account;
import banking.model.ChequeAccount;
import banking.model.Customer;
import banking.model.Employer;
import banking.model.InvestmentAccount;
import banking.model.SavingsAccount;
import java.math.BigDecimal;

// The brief says 10 sample records must be inserted into the database.
// This runs when the program starts, but ONLY if the customers table is empty,
// so the records are not added twice. Every sample customer's password is: password1
public class DatabaseSeeder {

    public static void seedIfEmpty() {
        CustomerDao customerDao = new CustomerDaoImpl();
        if (!customerDao.findAll().isEmpty()) {
            return;
        }
        AccountDao accountDao = new AccountDaoImpl();

        String[][] people = {
            {"Alice",   "Molefe",  "12 Independence Ave, Gaborone", "71234567", "alice"},
            {"Bob",     "Dube",    "45 Broadhurst, Gaborone",       "72345678", "bob"},
            {"Carol",   "Seretse", "7 Tlokweng Rd, Gaborone",       "73456789", "carol"},
            {"David",   "Kgosi",   "88 Main Mall, Francistown",     "74567890", "david"},
            {"Esther",  "Modise",  "3 Lobatse St, Lobatse",         "75678901", "esther"},
            {"Frank",   "Tau",     "21 Maun Rd, Maun",              "76789012", "frank"},
            {"Grace",   "Phiri",   "9 Palapye Cres, Palapye",       "77890123", "grace"},
            {"Henry",   "Sebina",  "56 Kasane Way, Kasane",         "71987654", "henry"},
            {"Irene",   "Mokoena", "14 Serowe Ave, Serowe",         "72876543", "irene"},
            {"Joseph",  "Nkwe",    "30 Molepolole Rd, Molepolole",  "73765432", "joseph"}
        };

        for (int i = 0; i < people.length; i++) {
            String[] p = people[i];
            String id = String.format("CUS%04d", i + 1);
            Customer c = new Customer(id, p[0], p[1], p[2], p[3],
                    p[4] + "@example.com", p[4], "password1");
            customerDao.save(c);

            // Give the customers different accounts so every account type is represented.
            String n = String.valueOf(1001 + accountDao.count());
            if (i % 3 == 0) {
                SavingsAccount s = new SavingsAccount("SAV-" + n, "Main Mall", c);
                s.deposit(new BigDecimal("1500.00"), "Opening deposit");
                accountDao.save(s);
            } else if (i % 3 == 1) {
                InvestmentAccount inv = new InvestmentAccount("INV-" + n, "Broadhurst", c,
                        new BigDecimal("2000.00"));
                accountDao.save(inv);
            } else {
                ChequeAccount chq = new ChequeAccount("CHQ-" + n, "Game City", c,
                        new Employer("Botswana Telecom", "Plot 22, Fairgrounds"));
                chq.deposit(new BigDecimal("3500.00"), "Salary");
                chq.withdraw(new BigDecimal("200.00"));
                accountDao.save(chq);
            }
        }
    }
}
