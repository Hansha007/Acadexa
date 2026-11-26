package com.acadexa.exception;

/**
 * Indicates an attempt to retrieve or access a subject that does not exist.
 */
public class SubjectNotFoundException extends RuntimeException {

    public SubjectNotFoundException(String message) {
        super(message);
    }
}
