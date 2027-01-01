package ir.aut.todo.domain.exception;

public class ConflictException extends DomainException {
    public ConflictException(String message) { super(message); }
}