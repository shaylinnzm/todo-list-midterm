package ir.aut.todo.service.dto;

import ir.aut.todo.domain.valueobject.Priority;
import java.time.LocalDate;

public record OverdueTaskView(
        long taskId,
        String taskTitle,
        String listName,
        Priority priority,
        LocalDate dueDate
) {
}