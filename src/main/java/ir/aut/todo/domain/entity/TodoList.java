package ir.aut.todo.domain.entity;

import ir.aut.todo.domain.valueobject.ListName;
import java.util.Objects;

public class TodoList {
    private final long id;
    private final long userId;
    private final ListName name;

    public TodoList(long id, long userId, ListName name) {
        this.id = id;
        this.userId = userId;
        this.name = Objects.requireNonNull(name);
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public ListName getName() { return name; }
    public boolean isOwnedBy(long candidateUserId) { return this.userId == candidateUserId; }
}