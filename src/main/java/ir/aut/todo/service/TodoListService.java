package ir.aut.todo.service;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.service.dto.TodoListSummary;
import java.util.List;

public interface TodoListService {
    TodoList createList(Long currentUserId, String rawName);
    List<TodoListSummary> viewLists(Long currentUserId);
    void deleteList(Long currentUserId, long listId);
}