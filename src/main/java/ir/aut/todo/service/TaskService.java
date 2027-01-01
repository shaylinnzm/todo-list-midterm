package ir.aut.todo.service;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TodoList;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class TaskService {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);
    private final TodoListService listService;

    public TaskService(TodoListService listService) {
        this.listService = listService;
    }

    public Task addTask(Long userId, long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        listService.getListByIdAndUser(userId, listId); // check ownership
        if (rawTitle == null) throw new IllegalArgumentException("Task title is required.");
        String title = rawTitle.trim();
        if (title.length() < 1 || title.length() > 80) {
            throw new IllegalArgumentException("Task title must be between 1 and 80 characters.");
        }
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be today or in the future.");
        }
        Task task = new Task(idGen.getAndIncrement(), listId, title, priority, dueDate, TaskStatus.NOT_DONE);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasksOfList(Long userId, long listId) {
        listService.getListByIdAndUser(userId, listId);
        List<Task> result = new ArrayList<>();
        for (Task t : tasks.values()) {
            if (t.getListId() == listId) result.add(t);
        }
        return result;
    }

    public Task getTaskOfUser(Long userId, long taskId) {
        Task task = tasks.get(taskId);
        if (task == null) throw new IllegalArgumentException("مورد یافت نشد");
        listService.getListByIdAndUser(userId, task.getListId()); // verify ownership
        return task;
    }

    public Task editTask(Long userId, long taskId, String rawTitle, Priority priority, LocalDate dueDate, boolean keepDueDate) {
        Task task = getTaskOfUser(userId, taskId);
        if (task.getStatus() != TaskStatus.NOT_DONE) {
            throw new IllegalStateException("Only NOT_DONE tasks can be edited.");
        }
        if (rawTitle == null) throw new IllegalArgumentException("Task title is required.");
        String title = rawTitle.trim();
        if (title.length() < 1 || title.length() > 80) {
            throw new IllegalArgumentException("Task title must be between 1 and 80 characters.");
        }
        if (priority == null) throw new IllegalArgumentException("Priority is required.");
        LocalDate finalDue = keepDueDate ? task.getDueDate() : dueDate;
        if (finalDue != null && finalDue.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be today or in the future.");
        }
        task.setTitle(title);
        task.setPriority(priority);
        task.setDueDate(finalDue);
        return task;
    }

    public Task changeStatus(Long userId, long taskId, TaskStatus newStatus) {
        Task task = getTaskOfUser(userId, taskId);
        if (task.getStatus() == newStatus) {
            throw new IllegalStateException("Task already has this status.");
        }
        task.setStatus(newStatus);
        return task;
    }

    public void deleteTask(Long userId, long taskId) {
        Task task = getTaskOfUser(userId, taskId);
        tasks.remove(task.getId());
    }

    public long countTasksOfList(long listId) {
        long count = 0;
        for (Task t : tasks.values()) if (t.getListId() == listId) count++;
        return count;
    }

    public long countIncompleteTasks(long listId) {
        long count = 0;
        for (Task t : tasks.values()) {
            if (t.getListId() == listId && t.getStatus() == TaskStatus.NOT_DONE) count++;
        }
        return count;
    }

    public List<Task> getOverdueTasks(Long userId) {
        List<TodoList> userLists = listService.getListsByUser(userId);
        List<Task> overdue = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (TodoList l : userLists) {
            for (Task t : tasks.values()) {
                if (t.getListId() == l.getId() && t.getStatus() == TaskStatus.NOT_DONE
                        && t.getDueDate() != null && t.getDueDate().isBefore(today)) {
                    overdue.add(t);
                }
            }
        }
        overdue.sort(Comparator.comparing(Task::getDueDate).thenComparingLong(Task::getId));
        return overdue;
    }
}