package ir.aut.todo.service.impl;

import ir.aut.todo.domain.entity.User;
import ir.aut.todo.domain.exception.ConflictException;
import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.PasswordHash;
import ir.aut.todo.domain.valueobject.Username;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.security.PasswordHasher;
import java.util.Objects;

public class AuthServiceImpl implements AuthService {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    // Injected via constructor (Dependency Inversion Principle)
    public AuthServiceImpl(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
    }

    @Override
    public User register(String rawUsername, String rawPassword) {
        Username username = Username.of(rawUsername);
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("Password is required.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must have at least 8 characters.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username is already taken.");
        }
        PasswordHash hash = passwordHasher.hash(rawPassword);
        return userRepository.create(username, hash);
    }

    @Override
    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new UnauthorizedException("Invalid username or password.");
        }
        Username username = Username.of(rawUsername);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password."));
        if (!passwordHasher.verify(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password.");
        }
        return user;
    }
}