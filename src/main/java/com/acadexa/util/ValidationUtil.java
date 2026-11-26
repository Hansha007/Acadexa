package com.acadexa.util;

/**
 * Provides reusable validation methods for common input requirements.
 */
public final class ValidationUtil {

    /**
     * Prevents creating instances of this utility class.
     */
    private ValidationUtil() {
    }

    /**
     * Ensures a string is not null, empty, or whitespace-only.
     *
     * @param value the string to validate
     * @param fieldName the name of the field used in any error message
     * @return the validated string
     * @throws IllegalArgumentException if the field name is invalid or the value is blank
     */
    public static String requireNonBlank(String value, String fieldName) {
        requireFieldName(fieldName);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value;
    }

    /**
     * Ensures an object reference is not null.
     *
     * @param value the object to validate
     * @param fieldName the name of the field used in any error message
     * @param <T> the object type
     * @return the validated object
     * @throws IllegalArgumentException if the field name is invalid or the value is null
     */
    public static <T> T requireNotNull(T value, String fieldName) {
        requireFieldName(fieldName);
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null.");
        }
        return value;
    }

    /**
     * Ensures an integer is greater than zero.
     *
     * @param value the integer to validate
     * @param fieldName the name of the field used in any error message
     * @return the validated integer
     * @throws IllegalArgumentException if the field name is invalid or the value is not positive
     */
    public static int requirePositive(int value, String fieldName) {
        requireFieldName(fieldName);
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    /**
     * Ensures a number is finite and greater than zero.
     *
     * @param value the number to validate
     * @param fieldName the name of the field used in any error message
     * @return the validated number
     * @throws IllegalArgumentException if the field name is invalid or the value is not finite and positive
     */
    public static double requirePositiveFinite(double value, String fieldName) {
        requireFieldName(fieldName);
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be finite and greater than zero.");
        }
        return value;
    }

    /**
     * Ensures a number is finite and greater than or equal to zero.
     *
     * @param value the number to validate
     * @param fieldName the name of the field used in any error message
     * @return the validated number
     * @throws IllegalArgumentException if the field name is invalid or the value is not finite and non-negative
     */
    public static double requireNonNegativeFinite(double value, String fieldName) {
        requireFieldName(fieldName);
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(fieldName + " must be finite and non-negative.");
        }
        return value;
    }

    /**
     * Ensures a field name is present so validation errors remain meaningful.
     *
     * @param fieldName the field name to validate
     * @throws IllegalArgumentException if the field name is null, empty, or whitespace-only
     */
    private static void requireFieldName(String fieldName) {
        if (fieldName == null || fieldName.isBlank()) {
            throw new IllegalArgumentException("fieldName must not be null or blank.");
        }
    }
}
