package ir.aut.todo;

import ir.aut.todo.domain.entity.TodoList;
import ir.aut.todo.domain.entity.User;
import ir.aut.todo.domain.exception.ConflictException;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.valueobject.Priority;
import ir.aut.todo.domain.valueobject.TaskStatus;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.inmemory.InMemoryTaskRepository;
import ir.aut.todo.repository.inmemory.InMemoryTodoListRepository;
import ir.aut.todo.repository.inmemory.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;
import ir.aut.todo.service.dto.TodoListSummary;
import ir.aut.todo.service.impl.AuthServiceImpl;
import ir.aut.todo.service.impl.TaskServiceImpl;
import ir.aut.todo.service.impl.TodoListServiceImpl;
import ir.aut.todo.service.security.PasswordHasher;
import ir.aut.todo.service.security.Sha256PasswordHasher;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class BehaviorVerificationTest {

    static class MutableClock extends Clock {
        private Instant instant;
        private final ZoneId zone;

        MutableClock(LocalDate date) {
            this.zone = ZoneId.of("UTC");
            this.instant = date.atStartOfDay(zone).toInstant();
        }

        void setDate(LocalDate date) {
            this.instant = date.atStartOfDay(zone).toInstant();
        }

        @Override public ZoneId getZone() { return zone; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return instant; }
    }

    public static void main(String[] args) {
        UserRepository userRepo = new InMemoryUserRepository();
        TodoListRepository listRepo = new InMemoryTodoListRepository();
        TaskRepository taskRepo = new InMemoryTaskRepository();
        PasswordHasher hasher = new Sha256PasswordHasher();
        MutableClock clock = new MutableClock(LocalDate.of(2026, 4, 1));

        AuthService auth = new AuthServiceImpl(userRepo, hasher);
        TodoListService listService = new TodoListServiceImpl(listRepo, taskRepo);
        TaskService taskService = new TaskServiceImpl(listRepo, taskRepo, clock);

        // US1: Register
        assertThrows(ValidationException.class, () -> auth.register("   ", "12345678"));
        assertThrows(ValidationException.class, () -> auth.register("ali", "1234567"));
        User ali = auth.register("  ali  ", "password123");
        assertEquals("ali", ali.getUsername().getValue());
        assertTrue(!ali.getPasswordHash().getValue().equals("password123"), "Password must be hashed");
        assertThrows(ConflictException.class, () -> auth.register("ali", "anotherPass9"));
        User sara = auth.register("sara", "saraPass123");
        System.out.println("[PASS] US1 Register");

        // US2 & US3: Login & Logout / Unauthorized guard
        assertThrows(UnauthorizedException.class, () -> auth.login("ali", "wrongPass"));
        User loggedInAli = auth.login(" ali ", "password123");
        assertEquals(ali.getId(), loggedInAli.getId());
        assertThrows(UnauthorizedException.class, () -> listService.createList(null, "Work"));
        System.out.println("[PASS] US2 & US3 Login/Logout Guard");

        // US4 & US5: Create & View Lists
        assertThrows(ValidationException.class, () -> listService.createList(ali.getId(), "   "));
        assertThrows(ValidationException.class, () -> listService.createList(ali.getId(), "a".repeat(41)));
        TodoList aliWork = listService.createList(ali.getId(), "  Work  ");
        assertThrows(ConflictException.class, () -> listService.createList(ali.getId(), "Work"));
        TodoList saraWork = listService.createList(sara.getId(), "Work");
        List<TodoListSummary> aliLists = listService.viewLists(ali.getId());
        assertEquals(1, aliLists.size());
        assertEquals(0L, aliLists.get(0).incompleteTaskCount());
        System.out.println("[PASS] US4 & US5 Create/View Lists");

        // Shared constraint: Cross-user access -> "Item not found [مورد یافت نشد]"
        try {
            taskService.viewTasksOfList(ali.getId(), saraWork.getId());
            throw new AssertionError("Expected NotFoundException");
        } catch (NotFoundException e) {
            assertTrue(e.getMessage().contains("مورد یافت نشد"), "Must contain مورد یافت نشد");
        }
        System.out.println("[PASS] Shared Ownership Isolation");

        // US7 & US8: Add & View Tasks
        LocalDate today = LocalDate.of(2026, 4, 1);
        assertThrows(ValidationException.class,
                () -> taskService.addTask(ali.getId(), aliWork.getId(), "Past", Priority.HIGH, today.minusDays(1)));
        TaskDetails t1 = taskService.addTask(ali.getId(), aliWork.getId(), "Task 1", Priority.HIGH, today);
        taskService.addTask(ali.getId(), aliWork.getId(), "Task 1", Priority.LOW, null); // Duplicate title allowed
        assertEquals(TaskStatus.NOT_DONE, t1.status());
        assertEquals(2, taskService.viewTasksOfList(ali.getId(), aliWork.getId()).size());
        System.out.println("[PASS] US7 & US8 Add/View Tasks");

        // US9: Edit Task (atomic rollback on invalid field)
        assertThrows(ValidationException.class,
                () -> taskService.editTask(ali.getId(), t1.id(), "   ", Priority.MEDIUM, today.plusDays(2)));
        assertEquals("Task 1", taskService.getTask(ali.getId(), t1.id()).title()); // unchanged
        TaskDetails editedT1 = taskService.editTask(ali.getId(), t1.id(), "Task 1 Updated", Priority.MEDIUM, null);
        assertTrue(editedT1.dueDate() == null, "Due date removal allowed");
        System.out.println("[PASS] US9 Edit Task");

        // US10: Change Task Status & US5 Count Update
        TaskDetails doneT1 = taskService.changeTaskStatus(ali.getId(), t1.id(), TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, doneT1.status());
        assertThrows(ValidationException.class,
                () -> taskService.changeTaskStatus(ali.getId(), t1.id(), TaskStatus.DONE));
        assertThrows(ValidationException.class,
                () -> taskService.editTask(ali.getId(), t1.id(), "Blocked", Priority.LOW, null));
        assertEquals(1L, listService.viewLists(ali.getId()).get(0).incompleteTaskCount());
        System.out.println("[PASS] US10 Change Status");

        // US6: Delete List Rules (even 1 DONE task blocks deletion)
        TodoList aliEmpty = listService.createList(ali.getId(), "Empty");
        listService.deleteList(ali.getId(), aliEmpty.getId());
        assertThrows(ValidationException.class, () -> listService.deleteList(ali.getId(), aliWork.getId()));
        System.out.println("[PASS] US6 Delete List Rules");

        // US11: Delete Task (both statuses allowed)
        taskService.deleteTask(ali.getId(), t1.id());
        assertThrows(NotFoundException.class, () -> taskService.getTask(ali.getId(), t1.id()));
        System.out.println("[PASS] US11 Delete Task");

        // US12: Overdue Tasks Ordering
        TaskDetails o1 = taskService.addTask(ali.getId(), aliWork.getId(), "Due Day 3", Priority.LOW, today.plusDays(2));
        TaskDetails o2 = taskService.addTask(ali.getId(), aliWork.getId(), "Due Day 2 A", Priority.HIGH, today.plusDays(1));
        TaskDetails o3 = taskService.addTask(ali.getId(), aliWork.getId(), "Due Day 2 B", Priority.MEDIUM, today.plusDays(1));
        clock.setDate(LocalDate.of(2026, 4, 5)); // Advance date so all 3 become overdue
        List<OverdueTaskView> overdue = taskService.viewOverdueTasks(ali.getId());
        assertEquals(3, overdue.size());
        assertEquals(o2.id(), overdue.get(0).taskId());
        assertEquals(o3.id(), overdue.get(1).taskId());
        assertEquals(o1.id(), overdue.get(2).taskId());
        System.out.println("[PASS] US12 Overdue Tasks Ordering");

        System.out.println("\n>>> ALL 12 USER STORIES VERIFIED SUCCESSFULLY! <<<");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected <" + expected + "> but got <" + actual + ">");
        }
    }

    private static void assertThrows(Class<? extends Throwable> exType, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (exType.isInstance(t)) return;
            throw new AssertionError("Expected " + exType.getSimpleName() + " but got " + t.getClass().getSimpleName(), t);
        }
        throw new AssertionError("Expected " + exType.getSimpleName() + " to be thrown");
    }
}