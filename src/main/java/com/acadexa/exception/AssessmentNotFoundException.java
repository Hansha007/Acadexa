package com.acadexa.exception;

/**
 * Indicates an attempt to retrieve or access an assessment that does not exist.
 */
public class AssessmentNotFoundException extends RuntimeException {

    public AssessmentNotFoundException(String message) {
        super(message);
    }
}
