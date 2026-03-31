package Ulity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputUtil {

    private InputUtil() {
    }

    public static int readInt(Scanner sc, String errorMessage) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(errorMessage);
            }
        }
    }

    public static double readDouble(Scanner sc, String errorMessage) {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(errorMessage);
            }
        }
    }

    public static int readIntMin(Scanner sc, int minValue, String errorMessage) {
        while (true) {
            int value = readInt(sc, errorMessage);
            if (value >= minValue) {
                return value;
            }
            System.out.println(errorMessage);
        }
    }

    public static double readDoubleRange(Scanner sc, double minValue, double maxValue, String errorMessage) {
        while (true) {
            double value = readDouble(sc, errorMessage);
            if (value >= minValue && value <= maxValue) {
                return value;
            }
            System.out.println(errorMessage);
        }
    }

    public static String readNonBlank(Scanner sc, String errorMessage) {
        while (true) {
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(errorMessage);
        }
    }

    public static LocalDateTime readDateTime(Scanner sc, String pattern, String errorMessage) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        while (true) {
            String raw = sc.nextLine().trim();
            try {
                return LocalDateTime.parse(raw, formatter);
            } catch (DateTimeParseException e) {
                System.out.println(errorMessage);
            }
        }
    }

    public static LocalDateTime readDateAtStartOfDay(Scanner sc, String pattern, String errorMessage) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        while (true) {
            String raw = sc.nextLine().trim();
            try {
                return LocalDate.parse(raw, formatter).atStartOfDay();
            } catch (DateTimeParseException e) {
                System.out.println(errorMessage);
            }
        }
    }
}
