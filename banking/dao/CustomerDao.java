package banking.dao;

import banking.model.Customer;
import java.util.Optional;

public interface CustomerDao extends GenericDao<Customer, String> {
    Optional<Customer> findByUsername(String username);
}
