package ir.aut.todo.service.dto;

public record TodoListSummary(long id, String name, long incompleteTaskCount) {
}