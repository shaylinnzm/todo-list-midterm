package ir.aut.todo.service;

import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;
import java.time.LocalDate;
import java.util.List;

public interface TaskService {
    TaskDetails addTask(Long currentUserId, long listId, String rawTitle, Priority priority, LocalDate dueDate);
    List<TaskDetails> viewTasksOfList(Long currentUserId, long listId);
    TaskDetails getTask(Long currentUserId, long taskId);
    TaskDetails editTask(Long currentUserId, long taskId, String rawNewTitle, Priority newPriority, LocalDate newDueDate);
    TaskDetails changeTaskStatus(Long currentUserId, long taskId, TaskStatus newStatus);
    void deleteTask(Long currentUserId, long taskId);
    List<OverdueTaskView> viewOverdueTasks(Long currentUserId);
}