package com.acadexa.model;

/**
 * Represents a subject and its identifying information and credit value.
 */
public class Subject {

    private final String subjectId;
    private String subjectCode;
    private String subjectName;
    private int credits;

    /**
     * Creates a subject with validated identifying information and credits.
     *
     * @param subjectId the subject's unique identifier
     * @param subjectCode the subject's code
     * @param subjectName the subject's name
     * @param credits the number of credits
     * @throws IllegalArgumentException if a required string is blank or credits is not positive
     */
    public Subject(String subjectId, String subjectCode, String subjectName, int credits) {
        this.subjectId = requireNonBlank(subjectId, "subjectId");
        this.subjectCode = requireNonBlank(subjectCode, "subjectCode");
        this.subjectName = requireNonBlank(subjectName, "subjectName");
        this.credits = requirePositiveCredits(credits);
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = requireNonBlank(subjectCode, "subjectCode");
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = requireNonBlank(subjectName, "subjectName");
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = requirePositiveCredits(credits);
    }

    @Override
    public String toString() {
        return "Subject{subjectId='" + subjectId + "', subjectCode='" + subjectCode
                + "', subjectName='" + subjectName + "', credits=" + credits + "}";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value;
    }

    private static int requirePositiveCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("credits must be positive.");
        }
        return credits;
    }
}
