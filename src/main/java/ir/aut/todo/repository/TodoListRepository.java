package ir.aut.todo.repository;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.ListName;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for managing TodoList persistence.
 * Distinguishes empty search results (Optional.empty() / empty List) from storage errors (DataAccessException).
 */
public interface TodoListRepository {
    /**
     * Persists a new TodoList owned by userId.
     * @throws DataAccessException if storage fails
     */
    TodoList create(long userId, ListName name) throws DataAccessException;

    /**
     * Finds a list by its ID.
     * @return Optional containing TodoList, or Optional.empty() if not found
     * @throws DataAccessException if storage query fails
     */
    Optional<TodoList> findById(long listId) throws DataAccessException;

    /**
     * Finds all lists owned by a user.
     * @return List of TodoLists (empty list if none exist)
     * @throws DataAccessException if storage query fails
     */
    List<TodoList> findAllByUserId(long userId) throws DataAccessException;

    /**
     * Checks if a user already has a list with the given name.
     * @return true if exists, false otherwise
     * @throws DataAccessException if storage query fails
     */
    boolean existsByUserIdAndName(long userId, ListName name) throws DataAccessException;

    /**
     * Deletes a list by its ID.
     * @return true if deleted, false if list was not found
     * @throws DataAccessException if storage fails
     */
    boolean deleteById(long listId) throws DataAccessException;
}