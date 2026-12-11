package com.musicschool.util;

import com.musicschool.exception.ValidationException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Static input-validation helpers (note the overloaded text() methods). */
public final class Validator {
    private Validator() { }

    public static String text(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }

    public static String text(String value, String field, int maxLen) throws ValidationException {
        String v = text(value, field);
        if (v.length() > maxLen) {
            throw new ValidationException(field + " must be at most " + maxLen + " characters.");
        }
        return v;
    }

    public static String email(String value) throws ValidationException {
        String v = text(value, "Email", 100);
        if (!v.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidationException("Enter a valid email address.");
        }
        return v;
    }

    public static String phone(String value) throws ValidationException {
        String v = text(value, "Phone");
        if (!v.matches("\\d{10}")) {
            throw new ValidationException("Phone must be exactly 10 digits.");
        }
        return v;
    }

    public static int positiveInt(String value, String field) throws ValidationException {
        try {
            int n = Integer.parseInt(text(value, field));
            if (n <= 0) throw new ValidationException(field + " must be greater than 0.");
            return n;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }

    public static LocalTime time(String value, String field) throws ValidationException {
        try {
            return LocalTime.parse(text(value, field));
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must be in 24-hour HH:mm format, e.g. 16:30.");
        }
    }

    public static void timeRange(LocalTime start, LocalTime end) throws ValidationException {
        if (!end.isAfter(start)) {
            throw new ValidationException("End time must be after start time.");
        }
    }
}
