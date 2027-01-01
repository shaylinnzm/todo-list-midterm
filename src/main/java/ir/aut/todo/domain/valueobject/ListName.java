package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;
import java.util.Objects;

public final class ListName {
    private final String value;

    private ListName(String value) { this.value = value; }

    public static ListName of(String raw) {
        if (raw == null) throw new ValidationException("List name is required.");
        String trimmed = raw.trim();
        if (trimmed.length() < 1 || trimmed.length() > 40) {
            throw new ValidationException("List name must be between 1 and 40 characters.");
        }
        return new ListName(trimmed);
    }

    public String getValue() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ListName that)) return false;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}