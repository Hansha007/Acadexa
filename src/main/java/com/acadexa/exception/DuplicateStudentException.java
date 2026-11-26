package com.acadexa.exception;

/**
 * Indicates an attempt to create a student record with an ID that already exists.
 */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String message) {
        super(message);
    }
}
