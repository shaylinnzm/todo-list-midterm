package ir.aut.todo.service;

import ir.aut.todo.domain.entity.User;

public interface AuthService {
    User register(String rawUsername, String rawPassword);
    User login(String rawUsername, String rawPassword);
}