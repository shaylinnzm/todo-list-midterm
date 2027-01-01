package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;

public enum TaskStatus {
    NOT_DONE("NOT_DONE (انجام‌نشده)"),
    DONE("DONE (انجام‌شده)");

    private final String label;

    TaskStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    public static TaskStatus fromInput(String input) {
        if (input == null) throw new ValidationException("Status is required (1: NOT_DONE, 2: DONE).");
        return switch (input.trim().toUpperCase()) {
            case "1", "NOT_DONE", "انجام‌نشده", "انجام نشده" -> NOT_DONE;
            case "2", "DONE", "انجام‌شده", "انجام شده" -> DONE;
            default -> throw new ValidationException("Invalid status. Choose 1 (NOT_DONE) or 2 (DONE).");
        };
    }
}