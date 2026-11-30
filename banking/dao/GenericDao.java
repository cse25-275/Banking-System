package banking.dao;

import java.util.List;
import java.util.Optional;

// The basic database operations (CRUD) every DAO has. T = the class, ID = the type of its key.
public interface GenericDao<T, ID> {
    void save(T item);                 // Create
    Optional<T> findById(ID id);       // Read one
    List<T> findAll();                 // Read all
    void update(T item);               // Update
    void deleteById(ID id);            // Delete
}
