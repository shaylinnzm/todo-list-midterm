package ir.aut.todo;

import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.ui.ConsoleUI;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        TodoListService listService = new TodoListService();
        TaskService taskService = new TaskService(listService);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        ConsoleUI ui = new ConsoleUI(authService, listService, taskService, scanner);
        ui.start();
    }
}