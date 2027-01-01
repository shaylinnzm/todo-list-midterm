package ir.aut.todo.service;

import ir.aut.todo.model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class AuthService {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);
    private final SecureRandom random = new SecureRandom();

    public User register(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        String username = rawUsername.trim();
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("Password must have at least 8 characters.");
        }
        for (User u : users.values()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                throw new IllegalStateException("Username is already taken.");
            }
        }
        String hash = hashPassword(rawPassword);
        User user = new User(idGen.getAndIncrement(), username, hash);
        users.put(user.getId(), user);
        return user;
    }

    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawPassword == null) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        String username = rawUsername.trim();
        for (User u : users.values()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (verifyPassword(rawPassword, u.getPasswordHash())) {
                    return u;
                }
                break;
            }
        }
        throw new IllegalArgumentException("Invalid username or password.");
    }

    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashed = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean verifyPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashed = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed).equals(parts[1]);
        } catch (Exception e) {
            return false;
        }
    }
}