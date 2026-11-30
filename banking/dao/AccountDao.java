package banking.dao;

import banking.model.Account;
import banking.model.Customer;
import java.util.List;

public interface AccountDao extends GenericDao<Account, String> {
    // All accounts that belong to one customer.
    List<Account> findByCustomer(Customer owner);

    // How many accounts exist (used to make the next account number).
    int count();
}
