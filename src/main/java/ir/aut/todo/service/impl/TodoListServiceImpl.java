package ir.aut.todo.service.impl;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.exception.ConflictException;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.ListName;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.TodoListSummary;
import java.util.List;
import java.util.Objects;

public class TodoListServiceImpl implements TodoListService {
    private final TodoListRepository todoListRepository;
    private final TaskRepository taskRepository;

    // Injected via constructor (DIP)
    public TodoListServiceImpl(TodoListRepository todoListRepository, TaskRepository taskRepository) {
        this.todoListRepository = Objects.requireNonNull(todoListRepository);
        this.taskRepository = Objects.requireNonNull(taskRepository);
    }

    @Override
    public TodoList createList(Long currentUserId, String rawName) {
        long userId = requireAuthenticated(currentUserId);
        ListName name = ListName.of(rawName);
        if (todoListRepository.existsByUserIdAndName(userId, name)) {
            throw new ConflictException("A list with this name already exists for your account.");
        }
        return todoListRepository.create(userId, name);
    }

    @Override
    public List<TodoListSummary> viewLists(Long currentUserId) {
        long userId = requireAuthenticated(currentUserId);
        return todoListRepository.findAllByUserId(userId).stream()
                .map(list -> {
                    long incompleteCount = taskRepository.countByListIdAndStatus(list.getId(), TaskStatus.NOT_DONE);
                    return new TodoListSummary(list.getId(), list.getName().getValue(), incompleteCount);
                })
                .toList();
    }

    @Override
    public void deleteList(Long currentUserId, long listId) {
        long userId = requireAuthenticated(currentUserId);
        if (listId <= 0) {
            throw new NotFoundException("Item not found [مورد یافت نشد]");
        }
        TodoList list = todoListRepository.findById(listId)
                .filter(l -> l.isOwnedBy(userId))
                .orElseThrow(() -> new NotFoundException("Item not found [مورد یافت نشد]"));

        long totalTasks = taskRepository.countByListId(list.getId());
        if (totalTasks > 0) {
            throw new ValidationException("Cannot delete non-empty list; it contains " + totalTasks + " task(s).");
        }
        todoListRepository.deleteById(list.getId());
    }

    private long requireAuthenticated(Long currentUserId) {
        if (currentUserId == null || currentUserId <= 0) {
            throw new UnauthorizedException("You must be logged in to perform this operation.");
        }
        return currentUserId;
    }
}