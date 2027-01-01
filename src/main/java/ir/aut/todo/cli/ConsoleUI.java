package ir.aut.todo.cli;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.entity.User;
import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.exception.DomainException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;
import ir.aut.todo.service.dto.TodoListSummary;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class ConsoleUI {
    private final AuthService authService;
    private final TodoListService todoListService;
    private final TaskService taskService;
    private final InputReader input;
    private User currentUser = null;

    public ConsoleUI(
            AuthService authService,
            TodoListService todoListService,
            TaskService taskService,
            InputReader input
    ) {
        this.authService = Objects.requireNonNull(authService);
        this.todoListService = Objects.requireNonNull(todoListService);
        this.taskService = Objects.requireNonNull(taskService);
        this.input = Objects.requireNonNull(input);
    }

    public void start() {
        System.out.println("===========================================");
        System.out.println("         To-Do List Management CLI         ");
        System.out.println("===========================================");
        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = handleGuestMenu();
                } else {
                    handleUserMenu();
                }
            } catch (DomainException | DataAccessException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private boolean handleGuestMenu() {
        System.out.println("\n--- Guest Menu ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("0. Exit Application");
        String choice = input.readLine("Choice: ").trim();

        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> { return false; }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private void handleUserMenu() {
        System.out.println("\n--- User Menu (" + currentUser.getUsername() + ") ---");
        System.out.println("1. Create List");
        System.out.println("2. View Lists");
        System.out.println("3. Delete List");
        System.out.println("4. Add Task");
        System.out.println("5. View Tasks of a List");
        System.out.println("6. Edit Task");
        System.out.println("7. Change Task Status");
        System.out.println("8. Delete Task");
        System.out.println("9. View Overdue Tasks");
        System.out.println("10. Logout");
        String choice = input.readLine("Choice: ").trim();

        switch (choice) {
            case "1" -> createList();
            case "2" -> viewLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> viewTasksOfList();
            case "6" -> editTask();
            case "7" -> changeTaskStatus();
            case "8" -> deleteTask();
            case "9" -> viewOverdueTasks();
            case "10" -> logout();
            default -> System.out.println("Invalid option.");
        }
    }

    private void register() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password (at least 8 chars): ");
        User user = authService.register(username, password);
        System.out.println("Registration successful! User ID: " + user.getId());
    }

    private void login() {
        String username = input.readLine("Username: ");
        String password = input.readLine("Password: ");
        currentUser = authService.login(username, password);
        System.out.println("Login successful! Welcome, " + currentUser.getUsername());
    }

    private void logout() {
        currentUser = null;
        System.out.println("Logged out successfully.");
    }

    private void createList() {
        String name = input.readLine("List Name (1-40 chars): ");
        TodoList created = todoListService.createList(currentUserId(), name);
        System.out.println("List '" + created.getName() + "' created with ID: " + created.getId());
    }

    private void viewLists() {
        List<TodoListSummary> lists = todoListService.viewLists(currentUserId());
        if (lists.isEmpty()) {
            System.out.println("You have no lists yet.");
            return;
        }
        System.out.println("ID | List Name | Incomplete Tasks");
        for (TodoListSummary summary : lists) {
            System.out.printf("%d | %s | %d%n", summary.id(), summary.name(), summary.incompleteTaskCount());
        }
    }

    private void deleteList() {
        long listId = input.readLong("List ID to delete: ");
        todoListService.deleteList(currentUserId(), listId);
        System.out.println("List deleted successfully.");
    }

    private void addTask() {
        long listId = input.readLong("List ID: ");
        String title = input.readLine("Task Title (1-80 chars): ");
        Priority priority = Priority.fromInput(input.readLine("Priority (1: LOW, 2: MEDIUM, 3: HIGH): "));
        LocalDate dueDate = input.readOptionalDate("Due Date YYYY-MM-DD (Optional - press Enter for none): ");
        TaskDetails created = taskService.addTask(currentUserId(), listId, title, priority, dueDate);
        System.out.println("Task added with ID: " + created.id());
    }

    private void viewTasksOfList() {
        long listId = input.readLong("List ID: ");
        List<TaskDetails> tasks = taskService.viewTasksOfList(currentUserId(), listId);
        if (tasks.isEmpty()) {
            System.out.println("This list is empty.");
            return;
        }
        System.out.println("ID | Title | Priority | Due Date | Status");
        for (TaskDetails t : tasks) {
            String dueStr = (t.dueDate() == null) ? "بدون مهلت" : t.dueDate().toString();
            System.out.printf("%d | %s | %s | %s | %s%n",
                    t.id(), t.title(), t.priority().getLabel(), dueStr, t.status().getLabel());
        }
    }

    private void editTask() {
        long taskId = input.readLong("Task ID to edit: ");
        TaskDetails existing = taskService.getTask(currentUserId(), taskId);

        String titleInput = input.readLine("New Title (Enter to keep '" + existing.title() + "'): ");
        String newTitle = titleInput.isEmpty() ? existing.title() : titleInput;

        String priorityInput = input.readLine("New Priority (1: LOW, 2: MEDIUM, 3: HIGH, Enter to keep '"
                + existing.priority().getLabel() + "'): ");
        Priority newPriority = priorityInput.trim().isEmpty() ? existing.priority() : Priority.fromInput(priorityInput);

        String currentDueLabel = existing.dueDate() == null ? "بدون مهلت" : existing.dueDate().toString();
        String dueInput = input.readLine("New Due Date YYYY-MM-DD (Enter to keep '" + currentDueLabel
                + "', '-' to remove): ").trim();
        LocalDate newDueDate;
        if (dueInput.isEmpty()) {
            newDueDate = existing.dueDate();
        } else if (dueInput.equals("-")) {
            newDueDate = null;
        } else {
            try {
                newDueDate = LocalDate.parse(dueInput);
            } catch (DateTimeParseException e) {
                throw new ValidationException("Invalid date format. Expected: YYYY-MM-DD");
            }
        }

        TaskDetails updated = taskService.editTask(currentUserId(), taskId, newTitle, newPriority, newDueDate);
        System.out.println("Task ID " + updated.id() + " edited successfully.");
    }

    private void changeTaskStatus() {
        long taskId = input.readLong("Task ID: ");
        TaskStatus targetStatus = TaskStatus.fromInput(input.readLine("New Status (1: NOT_DONE, 2: DONE): "));
        TaskDetails updated = taskService.changeTaskStatus(currentUserId(), taskId, targetStatus);
        System.out.println("Task status updated to: " + updated.status().getLabel());
    }

    private void deleteTask() {
        long taskId = input.readLong("Task ID to delete: ");
        TaskDetails task = taskService.getTask(currentUserId(), taskId);
        String confirm = input.readLine("Are you sure you want to delete '" + task.title() + "'? (yes/no): ").trim();
        if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes") || confirm.equals("بله")) {
            taskService.deleteTask(currentUserId(), taskId);
            System.out.println("Task deleted successfully.");
        } else {
            System.out.println("Deletion cancelled; task remains in list.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTaskView> overdue = taskService.viewOverdueTasks(currentUserId());
        if (overdue.isEmpty()) {
            System.out.println("No overdue tasks found.");
            return;
        }
        System.out.println("ID | Title | List Name | Priority | Due Date");
        for (OverdueTaskView t : overdue) {
            System.out.printf("%d | %s | %s | %s | %s%n",
                    t.taskId(), t.taskTitle(), t.listName(), t.priority().getLabel(), t.dueDate());
        }
    }

    private Long currentUserId() {
        return currentUser == null ? null : currentUser.getId();
    }
}