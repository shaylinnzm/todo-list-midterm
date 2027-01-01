package ir.aut.todo.ui;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TodoList;
import ir.aut.todo.model.User;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final AuthService authService;
    private final TodoListService listService;
    private final TaskService taskService;
    private final Scanner scanner;
    private User currentUser = null;

    public ConsoleUI(AuthService authService, TodoListService listService, TaskService taskService, Scanner scanner) {
        this.authService = authService;
        this.listService = listService;
        this.taskService = taskService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("===========================================");
        System.out.println("         To-Do List Management CLI         ");
        System.out.println("===========================================");
        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = guestMenu();
                } else {
                    userMenu();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private boolean guestMenu() {
        System.out.println("\n--- Guest Menu ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("0. Exit Application");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> {
                System.out.print("Username: ");
                String u = scanner.nextLine();
                System.out.print("Password (at least 8 chars): ");
                String p = scanner.nextLine();
                User user = authService.register(u, p);
                System.out.println("Registration successful! User ID: " + user.getId());
            }
            case "2" -> {
                System.out.print("Username: ");
                String u = scanner.nextLine();
                System.out.print("Password: ");
                String p = scanner.nextLine();
                currentUser = authService.login(u, p);
                System.out.println("Login successful! Welcome, " + currentUser.getUsername());
            }
            case "0" -> { return false; }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private void userMenu() {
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
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();
        Long uid = currentUser.getId();

        switch (choice) {
            case "1" -> {
                System.out.print("List Name (1-40 chars): ");
                TodoList l = listService.createList(uid, scanner.nextLine());
                System.out.println("List '" + l.getName() + "' created with ID: " + l.getId());
            }
            case "2" -> {
                List<TodoList> all = listService.getListsByUser(uid);
                if (all.isEmpty()) {
                    System.out.println("You have no lists yet.");
                    return;
                }
                System.out.println("ID | List Name | Incomplete Tasks");
                for (TodoList l : all) {
                    long inc = taskService.countIncompleteTasks(l.getId());
                    System.out.printf("%d | %s | %d%n", l.getId(), l.getName(), inc);
                }
            }
            case "3" -> {
                System.out.print("List ID to delete: ");
                long lid = Long.parseLong(scanner.nextLine().trim());
                long count = taskService.countTasksOfList(lid);
                listService.deleteList(uid, lid, count);
                System.out.println("List deleted successfully.");
            }
            case "4" -> {
                System.out.print("List ID: ");
                long lid = Long.parseLong(scanner.nextLine().trim());
                System.out.print("Task Title (1-80 chars): ");
                String title = scanner.nextLine();
                System.out.print("Priority (1: LOW, 2: MEDIUM, 3: HIGH): ");
                Priority pr = Priority.fromInput(scanner.nextLine());
                System.out.print("Due Date YYYY-MM-DD (Optional - press Enter for none): ");
                String ds = scanner.nextLine().trim();
                LocalDate dt = ds.isEmpty() ? null : LocalDate.parse(ds);
                Task t = taskService.addTask(uid, lid, title, pr, dt);
                System.out.println("Task added with ID: " + t.getId());
            }
            case "5" -> {
                System.out.print("List ID: ");
                long lid = Long.parseLong(scanner.nextLine().trim());
                List<Task> ts = taskService.getTasksOfList(uid, lid);
                if (ts.isEmpty()) {
                    System.out.println("This list is empty.");
                    return;
                }
                System.out.println("ID | Title | Priority | Due Date | Status");
                for (Task t : ts) {
                    String d = t.getDueDate() == null ? "بدون مهلت" : t.getDueDate().toString();
                    System.out.printf("%d | %s | %s | %s | %s%n",
                            t.getId(), t.getTitle(), t.getPriority().getLabel(), d, t.getStatus().getLabel());
                }
            }
            case "6" -> {
                System.out.print("Task ID to edit: ");
                long tid = Long.parseLong(scanner.nextLine().trim());
                Task ex = taskService.getTaskOfUser(uid, tid);
                System.out.print("New Title (Enter to keep '" + ex.getTitle() + "'): ");
                String ti = scanner.nextLine();
                String newT = ti.isEmpty() ? ex.getTitle() : ti;

                System.out.print("New Priority (1: LOW, 2: MEDIUM, 3: HIGH, Enter to keep): ");
                String pi = scanner.nextLine().trim();
                Priority newP = pi.isEmpty() ? ex.getPriority() : Priority.fromInput(pi);

                String currentDue = ex.getDueDate() == null ? "بدون مهلت" : ex.getDueDate().toString();
                System.out.print("New Due Date YYYY-MM-DD (Enter to keep '" + currentDue + "', '-' to remove): ");
                String di = scanner.nextLine().trim();
                LocalDate newD;
                boolean keep = false;
                if (di.isEmpty()) {
                    newD = ex.getDueDate();
                    keep = true;
                } else if (di.equals("-")) {
                    newD = null;
                } else {
                    newD = LocalDate.parse(di);
                }
                taskService.editTask(uid, tid, newT, newP, newD, keep);
                System.out.println("Task edited successfully.");
            }
            case "7" -> {
                System.out.print("Task ID: ");
                long tid = Long.parseLong(scanner.nextLine().trim());
                System.out.print("New Status (1: NOT_DONE, 2: DONE): ");
                TaskStatus st = TaskStatus.fromInput(scanner.nextLine());
                taskService.changeStatus(uid, tid, st);
                System.out.println("Task status updated successfully.");
            }
            case "8" -> {
                System.out.print("Task ID to delete: ");
                long tid = Long.parseLong(scanner.nextLine().trim());
                Task t = taskService.getTaskOfUser(uid, tid);
                System.out.print("Are you sure you want to delete '" + t.getTitle() + "'? (yes/no): ");
                String ans = scanner.nextLine().trim();
                if (ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes")) {
                    taskService.deleteTask(uid, tid);
                    System.out.println("Task deleted successfully.");
                } else {
                    System.out.println("Deletion cancelled; task remains in list.");
                }
            }
            case "9" -> {
                List<Task> ov = taskService.getOverdueTasks(uid);
                if (ov.isEmpty()) {
                    System.out.println("No overdue tasks found.");
                    return;
                }
                System.out.println("ID | Title | Priority | Due Date");
                for (Task t : ov) {
                    System.out.printf("%d | %s | %s | %s%n",
                            t.getId(), t.getTitle(), t.getPriority().getLabel(), t.getDueDate());
                }
            }
            case "10" -> {
                currentUser = null;
                System.out.println("Logged out successfully.");
            }
            default -> System.out.println("Invalid option.");
        }
    }
}