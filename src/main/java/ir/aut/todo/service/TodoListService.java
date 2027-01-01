package ir.aut.todo.service;

import ir.aut.todo.model.TodoList;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class TodoListService {
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public TodoList createList(Long userId, String rawName) {
        if (userId == null) throw new SecurityException("Please log in first.");
        if (rawName == null) throw new IllegalArgumentException("List name is required.");
        String name = rawName.trim();
        if (name.length() < 1 || name.length() > 40) {
            throw new IllegalArgumentException("List name must be between 1 and 40 characters.");
        }
        for (TodoList l : lists.values()) {
            if (l.getUserId() == userId && l.getName().equals(name)) {
                throw new IllegalStateException("A list with this name already exists for your account.");
            }
        }
        TodoList list = new TodoList(idGen.getAndIncrement(), userId, name);
        lists.put(list.getId(), list);
        return list;
    }

    public List<TodoList> getListsByUser(Long userId) {
        if (userId == null) throw new SecurityException("Please log in first.");
        List<TodoList> result = new ArrayList<>();
        for (TodoList l : lists.values()) {
            if (l.getUserId() == userId) result.add(l);
        }
        return result;
    }

    public TodoList getListByIdAndUser(Long userId, long listId) {
        if (userId == null) throw new SecurityException("Please log in first.");
        TodoList list = lists.get(listId);
        if (list == null || list.getUserId() != userId) {
            throw new IllegalArgumentException("مورد یافت نشد");
        }
        return list;
    }

    public void deleteList(Long userId, long listId, long totalTasksCount) {
        TodoList list = getListByIdAndUser(userId, listId);
        if (totalTasksCount > 0) {
            throw new IllegalStateException("Cannot delete a non-empty list; even 1 task prevents deletion.");
        }
        lists.remove(list.getId());
    }
}