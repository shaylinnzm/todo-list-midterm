package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.entity.User;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.valueobject.PasswordHash;
import ir.aut.todo.domain.valueobject.Username;
import ir.aut.todo.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public User create(Username username, PasswordHash passwordHash) {
        if (username == null || passwordHash == null) {
            throw new DataAccessException("User data cannot be null.");
        }
        long id = idGenerator.getAndIncrement();
        User user = new User(id, username, passwordHash);
        storage.put(id, user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        if (username == null) {
            throw new DataAccessException("Search username cannot be null.");
        }
        return storage.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<User> findById(long id) {
        if (id <= 0) {
            throw new DataAccessException("User ID must be positive.");
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public boolean existsByUsername(Username username) {
        return findByUsername(username).isPresent();
    }
}