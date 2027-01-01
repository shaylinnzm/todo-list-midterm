package ir.aut.todo.domain.valueobject;

import ir.aut.todo.domain.exception.ValidationException;
import java.util.Objects;

public final class PasswordHash {
    private final String value;

    private PasswordHash(String value) { this.value = value; }

    public static PasswordHash of(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Password hash cannot be empty.");
        }
        return new PasswordHash(value);
    }

    public String getValue() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PasswordHash that)) return false;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return "PasswordHash[PROTECTED]"; }
}