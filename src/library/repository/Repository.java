package library.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository contract (Generics + Interface).
 *
 * Every concrete repository talks to the MySQL database via JDBC and
 * exposes the same CRUD-shaped API, so the service layer can be written
 * against this interface regardless of the entity type.
 *
 * @param <T>  entity type (Book, Member, ...)
 * @param <K>  primary-key type (Integer for this project)
 */
public interface Repository<T, K> {

    /** Insert a new row and return the freshly assigned id, or null on failure. */
    Integer save(T entity);

    /** Update an existing row. Returns true on success. */
    boolean update(T entity);

    /** Delete the row with the given id. Returns true on success. */
    boolean deleteById(K id);

    /** Find one row by id. Empty Optional if not found. */
    Optional<T> findById(K id);

    /** Return every row. */
    List<T> findAll();
}
