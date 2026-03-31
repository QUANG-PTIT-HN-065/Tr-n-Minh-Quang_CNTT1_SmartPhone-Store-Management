package Ulity;

import java.time.LocalDateTime;

public class Validator {
    private Validator() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isPercentage(double value) {
        return value > 0 && value <= 100;
    }

    public static boolean isNonNegative(double value) {
        return value >= 0;
    }

    public static boolean isPositive(double value) {
        return value > 0;
    }

    public static boolean isPositive(int value) {
        return value > 0;
    }

    public static boolean isFutureOrPresent(LocalDateTime value) {
        return value != null && !value.isBefore(LocalDateTime.now());
    }

    public static boolean isTodayOrFuture(LocalDateTime value) {
        return value != null && !value.toLocalDate().isBefore(LocalDateTime.now().toLocalDate());
    }

    public static boolean isAfter(LocalDateTime start, LocalDateTime end) {
        return start != null && end != null && end.isAfter(start);
    }
}
