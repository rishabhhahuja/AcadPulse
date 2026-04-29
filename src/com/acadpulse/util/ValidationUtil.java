package com.acadpulse.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * ValidationUtil.java - Input validation helper methods.
 *
 * Centralizes all validation so the same rules apply
 * everywhere in the application.
 *
 * USED BY: StudentService, MarksService, UI panels
 */
public class ValidationUtil {

    // Date format used throughout the app
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * Validates an email address.
     * Must contain @ and at least one dot after @.
     * Examples:
     *  VALID:   "rahul@gmail.com", "student@school.edu"
     *  INVALID: "rahul@", "@gmail", "nodot@domain"
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return email.matches("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,6}$");
    }

    /**
     * Validates a phone number.
     * Accepts exactly 10 digits (optionally with +91 prefix or spaces).
     * Examples:
     *  VALID:   "9876543210", "+91 9876543210", "98765 43210"
     *  INVALID: "12345", "abcdefghij"
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        // Remove spaces, dashes, and +91 prefix for checking
        String cleaned = phone.replaceAll("[\\s\\-]", "").replaceAll("^\\+91", "");
        return cleaned.matches("^[6-9][0-9]{9}$"); // Indian phone format
    }

    /**
     * Validates a date string in format YYYY-MM-DD.
     * Examples:
     *  VALID:   "2024-01-15", "2023-12-31"
     *  INVALID: "15-01-2024", "2024/01/15", "2024-13-01"
     */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return false;
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        sdf.setLenient(false); // Strict parsing (no auto-correction)
        try {
            sdf.parse(dateStr.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * Validates that a numeric value is within a range.
     * @param value   the number to check
     * @param min     minimum allowed value (inclusive)
     * @param max     maximum allowed value (inclusive)
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    /**
     * Checks if a string is not null and not empty/blank.
     */
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    /**
     * Returns today's date as a string in YYYY-MM-DD format.
     * Useful as default value for date fields.
     */
    public static String today() {
        return new SimpleDateFormat(DATE_FORMAT).format(new java.util.Date());
    }

    /**
     * Cleans a string: trims whitespace, handles null safely.
     * Returns empty string if null.
     */
    public static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
