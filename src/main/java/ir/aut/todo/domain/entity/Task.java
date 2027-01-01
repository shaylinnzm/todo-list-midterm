package ir.aut.todo.domain.entity;

import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.domain.valueobject.TaskTitle;
import java.time.LocalDate;
import java.util.Objects;

public class Task {
    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;

    public Task(long id, long listId, TaskTitle title, Priority priority, LocalDate dueDate, TaskStatus status) {
        this.id = id;
        this.listId = listId;
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.dueDate = dueDate;
        this.status = Objects.requireNonNull(status);
    }

    public long getId() { return id; }
    public long getListId() { return listId; }
    public TaskTitle getTitle() { return title; }
    public Priority getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public TaskStatus getStatus() { return status; }

    public void updateDetails(TaskTitle newTitle, Priority newPriority, LocalDate newDueDate) {
        if (this.status != TaskStatus.NOT_DONE) {
            throw new ValidationException("Only NOT_DONE tasks can be edited.");
        }
        this.title = Objects.requireNonNull(newTitle);
        this.priority = Objects.requireNonNull(newPriority);
        this.dueDate = newDueDate;
    }

    public void changeStatus(TaskStatus newStatus) {
        if (this.status == Objects.requireNonNull(newStatus)) {
            throw new ValidationException("Task already has this status.");
        }
        this.status = newStatus;
    }

    public boolean isOverdue(LocalDate today) {
        return status == TaskStatus.NOT_DONE && dueDate != null && dueDate.isBefore(today);
    }
}