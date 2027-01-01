package ir.aut.todo;

import ir.aut.todo.cli.ConsoleUI;
import ir.aut.todo.cli.InputReader;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.inmemory.InMemoryTaskRepository;
import ir.aut.todo.repository.inmemory.InMemoryTodoListRepository;
import ir.aut.todo.repository.inmemory.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.impl.AuthServiceImpl;
import ir.aut.todo.service.impl.TaskServiceImpl;
import ir.aut.todo.service.impl.TodoListServiceImpl;
import ir.aut.todo.service.security.PasswordHasher;
import ir.aut.todo.service.security.Sha256PasswordHasher;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Dependency Injection & Wiring
        UserRepository userRepository = new InMemoryUserRepository();
        TodoListRepository todoListRepository = new InMemoryTodoListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();
        PasswordHasher passwordHasher = new Sha256PasswordHasher();
        Clock clock = Clock.systemDefaultZone();

        AuthService authService = new AuthServiceImpl(userRepository, passwordHasher);
        TodoListService todoListService = new TodoListServiceImpl(todoListRepository, taskRepository);
        TaskService taskService = new TaskServiceImpl(todoListRepository, taskRepository, clock);

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        InputReader inputReader = new InputReader(scanner);
        ConsoleUI consoleUI = new ConsoleUI(authService, todoListService, taskService, inputReader);
        consoleUI.start();
    }
}