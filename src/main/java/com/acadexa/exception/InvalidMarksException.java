package com.acadexa.exception;

/**
 * Indicates that a supplied marks value is invalid.
 */
public class InvalidMarksException extends IllegalArgumentException {

    public InvalidMarksException(String message) {
        super(message);
    }
}
