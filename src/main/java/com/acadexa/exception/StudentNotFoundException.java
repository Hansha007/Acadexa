package com.acadexa.exception;

/**
 * Indicates an attempt to retrieve or access a student who does not exist.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String message) {
        super(message);
    }
}
