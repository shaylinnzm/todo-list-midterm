package ir.aut.todo.service.dto;

import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import java.time.LocalDate;

public record TaskDetails(
        long id,
        long listId,
        String title,
        Priority priority,
        LocalDate dueDate,
        TaskStatus status
) {
}