package ir.aut.todo.model;

import java.time.LocalDate;

public class Task {
    private final long id;
    private final long listId;
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;

    public Task(long id, long listId, String title, Priority priority, LocalDate dueDate, TaskStatus status) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
    }

    public long getId() { return id; }
    public long getListId() { return listId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}