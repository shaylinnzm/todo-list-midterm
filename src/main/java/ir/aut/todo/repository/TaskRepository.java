package ir.aut.todo.repository;

import ir.aut.todo.domain.entity.Task;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.domain.valueobject.TaskTitle;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository contract for managing Task persistence.
 * Distinguishes empty search results (Optional.empty() / empty List) from storage errors (DataAccessException).
 */
public interface TaskRepository {
    /**
     * Creates and persists a new Task in a list.
     * @throws DataAccessException if storage fails
     */
    Task create(long listId, TaskTitle title, Priority priority, LocalDate dueDate, TaskStatus initialStatus)
            throws DataAccessException;

    /**
     * Persists updates to an existing Task.
     * @throws DataAccessException if task does not exist or storage fails
     */
    Task save(Task task) throws DataAccessException;

    /**
     * Finds a task by ID.
     * @return Optional containing Task, or Optional.empty() if not found
     * @throws DataAccessException if storage query fails
     */
    Optional<Task> findById(long taskId) throws DataAccessException;

    /**
     * Finds all tasks belonging to a list.
     * @return List of Tasks (empty list if none exist)
     * @throws DataAccessException if storage query fails
     */
    List<Task> findAllByListId(long listId) throws DataAccessException;

    /**
     * Counts all tasks in a list.
     * @throws DataAccessException if storage query fails
     */
    long countByListId(long listId) throws DataAccessException;

    /**
     * Counts tasks in a list matching a status.
     * @throws DataAccessException if storage query fails
     */
    long countByListIdAndStatus(long listId, TaskStatus status) throws DataAccessException;

    /**
     * Deletes a task by ID.
     * @return true if deleted, false if not found
     * @throws DataAccessException if storage fails
     */
    boolean deleteById(long taskId) throws DataAccessException;
}