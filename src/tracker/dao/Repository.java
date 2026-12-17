package tracker.dao;

import tracker.exception.DatabaseException;
import java.util.List;

/**
 * Unit 5: Generic Interface (Repository<T>)
 * Defines common CRUD database operations for any entity type T.
 */
public interface Repository<T> {

    void add(T item) throws DatabaseException;

    void update(T item) throws DatabaseException;

    void delete(int id) throws DatabaseException;

    List<T> getAll() throws DatabaseException;
}
