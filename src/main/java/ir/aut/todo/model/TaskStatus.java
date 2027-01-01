package ir.aut.todo.model;

public enum TaskStatus {
    NOT_DONE("NOT_DONE (انجام‌نشده)"),
    DONE("DONE (انجام‌شده)");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TaskStatus fromInput(String input) {
        if (input == null) return null;
        return switch (input.trim().toUpperCase()) {
            case "1", "NOT_DONE", "انجام‌نشده", "انجام نشده" -> NOT_DONE;
            case "2", "DONE", "انجام‌شده", "انجام شده" -> DONE;
            default -> null;
        };
    }
}