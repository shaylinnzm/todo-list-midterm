package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.entity.Task;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.domain.valueobject.TaskTitle;
import ir.aut.todo.repository.TaskRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Task create(long listId, TaskTitle title, Priority priority, LocalDate dueDate, TaskStatus initialStatus) {
        if (listId <= 0 || title == null || priority == null || initialStatus == null) {
            throw new DataAccessException("Invalid Task creation parameters.");
        }
        long id = idGenerator.getAndIncrement();
        Task task = new Task(id, listId, title, priority, dueDate, initialStatus);
        storage.put(id, task);
        return task;
    }

    @Override
    public Task save(Task task) {
        if (task == null || !storage.containsKey(task.getId())) {
            throw new DataAccessException("Task does not exist in storage.");
        }
        storage.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(long taskId) {
        if (taskId <= 0) {
            throw new DataAccessException("Task ID must be positive.");
        }
        return Optional.ofNullable(storage.get(taskId));
    }

    @Override
    public List<Task> findAllByListId(long listId) {
        if (listId <= 0) {
            throw new DataAccessException("List ID must be positive.");
        }
        return storage.values().stream()
                .filter(task -> task.getListId() == listId)
                .toList();
    }

    @Override
    public long countByListId(long listId) {
        if (listId <= 0) {
            throw new DataAccessException("List ID must be positive.");
        }
        return storage.values().stream()
                .filter(task -> task.getListId() == listId)
                .count();
    }

    @Override
    public long countByListIdAndStatus(long listId, TaskStatus status) {
        if (listId <= 0 || status == null) {
            throw new DataAccessException("Invalid parameters for task count.");
        }
        return storage.values().stream()
                .filter(task -> task.getListId() == listId && task.getStatus() == status)
                .count();
    }

    @Override
    public boolean deleteById(long taskId) {
        if (taskId <= 0) {
            throw new DataAccessException("Task ID must be positive.");
        }
        return storage.remove(taskId) != null;
    }
}