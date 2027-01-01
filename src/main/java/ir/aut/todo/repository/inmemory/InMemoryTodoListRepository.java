package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.ListName;
import ir.aut.todo.repository.TodoListRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Long, TodoList> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public TodoList create(long userId, ListName name) {
        if (userId <= 0 || name == null) {
            throw new DataAccessException("Invalid TodoList creation parameters.");
        }
        long id = idGenerator.getAndIncrement();
        TodoList list = new TodoList(id, userId, name);
        storage.put(id, list);
        return list;
    }

    @Override
    public Optional<TodoList> findById(long listId) {
        if (listId <= 0) {
            throw new DataAccessException("List ID must be positive.");
        }
        return Optional.ofNullable(storage.get(listId));
    }

    @Override
    public List<TodoList> findAllByUserId(long userId) {
        if (userId <= 0) {
            throw new DataAccessException("User ID must be positive.");
        }
        return storage.values().stream()
                .filter(list -> list.isOwnedBy(userId))
                .toList();
    }

    @Override
    public boolean existsByUserIdAndName(long userId, ListName name) {
        if (userId <= 0 || name == null) {
            throw new DataAccessException("Invalid parameters for checking list existence.");
        }
        return storage.values().stream()
                .anyMatch(list -> list.isOwnedBy(userId) && list.getName().equals(name));
    }

    @Override
    public boolean deleteById(long listId) {
        if (listId <= 0) {
            throw new DataAccessException("List ID must be positive.");
        }
        return storage.remove(listId) != null;
    }
}