package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;
import java.util.Objects;

public final class TaskTitle {
    private final String value;

    private TaskTitle(String value) { this.value = value; }

    public static TaskTitle of(String raw) {
        if (raw == null) throw new ValidationException("Task title is required.");
        String trimmed = raw.trim();
        if (trimmed.length() < 1 || trimmed.length() > 80) {
            throw new ValidationException("Task title must be between 1 and 80 characters.");
        }
        return new TaskTitle(trimmed);
    }

    public String getValue() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskTitle that)) return false;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}