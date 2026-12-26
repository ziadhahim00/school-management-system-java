package school.util;

import java.math.BigDecimal;

/**
 * Validation rules shared by the model classes and the console input.
 * Each method returns the cleaned value or throws an {@link IllegalArgumentException}
 * whose message can be shown to the user.
 */
public final class Validator {

    private static final int MIN_PHONE_DIGITS = 5;

    private Validator() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    /** Returns the trimmed text, or an empty string when the value is missing. */
    public static String optionalText(String value) {
        return value == null ? "" : value.trim();
    }

    public static String requirePhone(String value, String fieldName) {
        String phone = requireText(value, fieldName);
        long digits = phone.chars().filter(Character::isDigit).count();
        if (!phone.matches("\\+?[\\d ()-]+") || digits < MIN_PHONE_DIGITS) {
            throw new IllegalArgumentException(fieldName + " must be a phone number, such as 011 555 0100.");
        }
        return phone;
    }

    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    public static int requireNotNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }

    public static double requirePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be a number greater than zero.");
        }
        return value;
    }

    /** Accepts zero or more, with at most two decimal places. */
    public static BigDecimal requireMoney(BigDecimal value, String fieldName) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative or empty.");
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(fieldName + " can have at most two decimal places.");
        }
        return value.setScale(2);
    }

    public static BigDecimal requirePositiveMoney(BigDecimal value, String fieldName) {
        BigDecimal money = requireMoney(value, fieldName);
        if (money.signum() == 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        return money;
    }
}
