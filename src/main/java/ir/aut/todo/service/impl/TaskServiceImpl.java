package ir.aut.todo.service.impl;

import ir.aut.todo.domain.entity.Task;
import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.domain.valueobject.TaskTitle;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class TaskServiceImpl implements TaskService {
    private final TodoListRepository todoListRepository;
    private final TaskRepository taskRepository;
    private final Clock clock;

    // Injected via constructor (DIP)
    public TaskServiceImpl(TodoListRepository todoListRepository, TaskRepository taskRepository, Clock clock) {
        this.todoListRepository = Objects.requireNonNull(todoListRepository);
        this.taskRepository = Objects.requireNonNull(taskRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public TaskDetails addTask(Long currentUserId, long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        long userId = requireAuthenticated(currentUserId);
        TodoList list = requireOwnedList(userId, listId);
        TaskTitle title = TaskTitle.of(rawTitle);
        if (priority == null) {
            throw new ValidationException("Priority is required.");
        }
        validateDueDateFromToday(dueDate);
        Task created = taskRepository.create(list.getId(), title, priority, dueDate, TaskStatus.NOT_DONE);
        return toDetails(created);
    }

    @Override
    public List<TaskDetails> viewTasksOfList(Long currentUserId, long listId) {
        long userId = requireAuthenticated(currentUserId);
        TodoList list = requireOwnedList(userId, listId);
        return taskRepository.findAllByListId(list.getId()).stream()
                .map(this::toDetails)
                .toList();
    }

    @Override
    public TaskDetails getTask(Long currentUserId, long taskId) {
        long userId = requireAuthenticated(currentUserId);
        return toDetails(requireOwnedTask(userId, taskId));
    }

    @Override
    public TaskDetails editTask(Long currentUserId, long taskId, String rawNewTitle, Priority newPriority, LocalDate newDueDate) {
        long userId = requireAuthenticated(currentUserId);
        Task task = requireOwnedTask(userId, taskId);
        if (task.getStatus() != TaskStatus.NOT_DONE) {
            throw new ValidationException("Only NOT_DONE tasks can be edited.");
        }
        TaskTitle validatedTitle = TaskTitle.of(rawNewTitle);
        if (newPriority == null) {
            throw new ValidationException("Priority is required.");
        }
        validateDueDateFromToday(newDueDate);

        task.updateDetails(validatedTitle, newPriority, newDueDate);
        return toDetails(taskRepository.save(task));
    }

    @Override
    public TaskDetails changeTaskStatus(Long currentUserId, long taskId, TaskStatus newStatus) {
        long userId = requireAuthenticated(currentUserId);
        Task task = requireOwnedTask(userId, taskId);
        task.changeStatus(newStatus);
        return toDetails(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long currentUserId, long taskId) {
        long userId = requireAuthenticated(currentUserId);
        Task task = requireOwnedTask(userId, taskId);
        taskRepository.deleteById(task.getId());
    }

    @Override
    public List<OverdueTaskView> viewOverdueTasks(Long currentUserId) {
        long userId = requireAuthenticated(currentUserId);
        LocalDate today = LocalDate.now(clock);
        List<TodoList> userLists = todoListRepository.findAllByUserId(userId);
        List<OverdueTaskView> overdueTasks = new ArrayList<>();

        for (TodoList list : userLists) {
            for (Task task : taskRepository.findAllByListId(list.getId())) {
                if (task.isOverdue(today)) {
                    overdueTasks.add(new OverdueTaskView(
                            task.getId(),
                            task.getTitle().getValue(),
                            list.getName().getValue(),
                            task.getPriority(),
                            task.getDueDate()
                    ));
                }
            }
        }

        overdueTasks.sort(
                Comparator.comparing(OverdueTaskView::dueDate)
                        .thenComparingLong(OverdueTaskView::taskId)
        );
        return overdueTasks;
    }

    private long requireAuthenticated(Long currentUserId) {
        if (currentUserId == null || currentUserId <= 0) {
            throw new UnauthorizedException("You must be logged in to perform this operation.");
        }
        return currentUserId;
    }

    private TodoList requireOwnedList(long userId, long listId) {
        if (listId <= 0) {
            throw new NotFoundException("Item not found [مورد یافت نشد]");
        }
        return todoListRepository.findById(listId)
                .filter(l -> l.isOwnedBy(userId))
                .orElseThrow(() -> new NotFoundException("Item not found [مورد یافت نشد]"));
    }

    private Task requireOwnedTask(long userId, long taskId) {
        if (taskId <= 0) {
            throw new NotFoundException("Item not found [مورد یافت نشد]");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Item not found [مورد یافت نشد]"));
        todoListRepository.findById(task.getListId())
                .filter(l -> l.isOwnedBy(userId))
                .orElseThrow(() -> new NotFoundException("Item not found [مورد یافت نشد]"));
        return task;
    }

    private void validateDueDateFromToday(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now(clock))) {
            throw new ValidationException("Due date must be today or in the future.");
        }
    }

    private TaskDetails toDetails(Task task) {
        return new TaskDetails(
                task.getId(),
                task.getListId(),
                task.getTitle().getValue(),
                task.getPriority(),
                task.getDueDate(),
                task.getStatus()
        );
    }
}