package ir.aut.todo.cli;

import ir.aut.todo.domain.exception.ValidationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputReader {
    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public long readLong(String prompt) {
        String raw = readLine(prompt).trim();
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new ValidationException("Please enter a valid numeric ID.");
        }
    }

    public LocalDate readOptionalDate(String prompt) {
        String raw = readLine(prompt).trim();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid date format. Expected: YYYY-MM-DD");
        }
    }
}