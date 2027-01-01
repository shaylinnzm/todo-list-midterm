package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;

public enum Priority {
    LOW("LOW (کم)"),
    MEDIUM("MEDIUM (متوسط)"),
    HIGH("HIGH (زیاد)");

    private final String label;

    Priority(String label) { this.label = label; }

    public String getLabel() { return label; }

    public static Priority fromInput(String input) {
        if (input == null) throw new ValidationException("Priority is required (1: LOW, 2: MEDIUM, 3: HIGH).");
        return switch (input.trim().toUpperCase()) {
            case "1", "LOW", "کم" -> LOW;
            case "2", "MEDIUM", "متوسط" -> MEDIUM;
            case "3", "HIGH", "زیاد" -> HIGH;
            default -> throw new ValidationException("Invalid priority. Choose 1 (LOW), 2 (MEDIUM), or 3 (HIGH).");
        };
    }
}