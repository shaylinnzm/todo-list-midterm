package ir.aut.todo.model;

public enum Priority {
    LOW("LOW (کم)"),
    MEDIUM("MEDIUM (متوسط)"),
    HIGH("HIGH (زیاد)");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Priority fromInput(String input) {
        if (input == null) return null;
        return switch (input.trim().toUpperCase()) {
            case "1", "LOW", "کم" -> LOW;
            case "2", "MEDIUM", "متوسط" -> MEDIUM;
            case "3", "HIGH", "زیاد" -> HIGH;
            default -> null;
        };
    }
}