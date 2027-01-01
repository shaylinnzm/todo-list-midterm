package ir.aut.todo.repository;

import ir.aut.todo.domain.entity.User;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.PasswordHash;
import ir.aut.todo.domain.valueobject.Username;
import java.util.Optional;

/**
 * Repository contract for managing User persistence.
 * Distinguishes empty search results (Optional.empty()) from storage errors (DataAccessException).
 */
public interface UserRepository {
    /**
     * Persists a new user.
     * @throws DataAccessException if storage fails
     */
    User create(Username username, PasswordHash passwordHash) throws DataAccessException;

    /**
     * Finds a user by username.
     * @return Optional containing User if found, or Optional.empty() if not found
     * @throws DataAccessException if storage query fails
     */
    Optional<User> findByUsername(Username username) throws DataAccessException;

    /**
     * Finds a user by unique ID.
     * @return Optional containing User if found, or Optional.empty() if not found
     * @throws DataAccessException if storage query fails
     */
    Optional<User> findById(long id) throws DataAccessException;

    /**
     * Checks if a username already exists.
     * @return true if exists, false otherwise
     * @throws DataAccessException if storage query fails
     */
    boolean existsByUsername(Username username) throws DataAccessException;
}