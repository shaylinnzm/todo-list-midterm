package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;
import java.util.Objects;

public final class Username {
    private final String value;

    private Username(String value) { this.value = value; }

    public static Username of(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException("Username is required.");
        }
        return new Username(raw.trim());
    }

    public String getValue() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Username that)) return false;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}