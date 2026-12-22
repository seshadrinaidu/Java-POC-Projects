package com.CarRentalII.ui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Line-based console input/output helper that avoids Scanner buffer bugs
 * and handles EOF cleanly.
 */
public class ConsoleIO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");

    private final Scanner scanner;

    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new EndOfInputException();
        }
        return scanner.nextLine().trim();
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                printError("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                printError("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value > 0) {
                    return value;
                }
                printError("Value must be greater than zero.");
            } catch (NumberFormatException e) {
                printError("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public Integer readOptionalInt(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            if (raw.isEmpty()) {
                return null;
            }
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
                printError("Please enter a number between " + min + " and " + max + ", or leave blank.");
            } catch (NumberFormatException e) {
                printError("Invalid number. Enter an integer or leave blank.");
            }
        }
    }

    public BigDecimal readDecimal(String prompt, boolean allowZero) {
        while (true) {
            String raw = readLine(prompt);
            try {
                BigDecimal value = new BigDecimal(raw);
                boolean valid = allowZero ? value.signum() >= 0 : value.signum() > 0;
                if (valid) {
                    return value;
                }
                printError(allowZero ? "Amount cannot be negative." : "Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                printError("Invalid amount. Please enter a valid numeric value.");
            }
        }
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (!raw.isEmpty()) {
                return raw;
            }
            printError("Input cannot be empty.");
        }
    }

    public String readOptionalString(String prompt) {
        String raw = readLine(prompt);
        return raw.isEmpty() ? null : raw;
    }

    public LocalDate readDateOrDefault(String prompt, LocalDate defaultDate) {
        while (true) {
            String raw = readLine(prompt + " [yyyy-MM-dd, Enter for " + defaultDate + "]: ");
            if (raw.isEmpty()) {
                return defaultDate;
            }
            try {
                return LocalDate.parse(raw, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                printError("Invalid date format. Please use yyyy-MM-dd (e.g., " + defaultDate + ").");
            }
        }
    }

    public boolean readConfirmation(String prompt) {
        while (true) {
            String raw = readLine(prompt + " (y/n): ").toLowerCase();
            if (raw.equals("y") || raw.equals("yes")) {
                return true;
            }
            if (raw.equals("n") || raw.equals("no")) {
                return false;
            }
            printError("Please enter 'y' or 'n'.");
        }
    }

    public void printHeader(String title) {
        String bar = "=".repeat(Math.max(44, title.length() + 12));
        System.out.println("\n" + bar);
        System.out.println("  " + title);
        System.out.println(bar);
    }

    public void printInfo(String message) {
        System.out.println(message);
    }

    public void printSuccess(String message) {
        System.out.println("[OK] " + message);
    }

    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public static String formatMoney(BigDecimal amount) {
        return "Rs. " + CURRENCY_FORMAT.format(amount);
    }

    public static class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
