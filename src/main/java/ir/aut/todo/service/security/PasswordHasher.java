package ir.aut.todo.service.security;

import ir.aut.todo.domain.valueobject.PasswordHash;

public interface PasswordHasher {
    PasswordHash hash(String rawPassword);
    boolean verify(String rawPassword, PasswordHash storedHash);
}