package com.acadexa.model;

import java.time.LocalDate;

/**
 * Represents an assessment associated with a subject.
 */
public class Assessment {

    private final String assessmentId;
    private String assessmentName;
    private Subject subject;
    private double maxMarks;
    private double passingMarks;
    private LocalDate assessmentDate;

    /**
     * Creates an assessment with validated details and marks.
     *
     * @param assessmentId the assessment's unique identifier
     * @param assessmentName the assessment's name
     * @param subject the subject being assessed
     * @param maxMarks the maximum marks available
     * @param passingMarks the marks required to pass
     * @param assessmentDate the date of the assessment
     * @throws IllegalArgumentException if any supplied value is invalid
     */
    public Assessment(String assessmentId, String assessmentName, Subject subject, double maxMarks,
            double passingMarks, LocalDate assessmentDate) {
        this.assessmentId = requireNonBlank(assessmentId, "assessmentId");
        this.assessmentName = requireNonBlank(assessmentName, "assessmentName");
        this.subject = requireSubject(subject);
        this.maxMarks = requireValidMaxMarks(maxMarks);
        this.passingMarks = requireValidPassingMarks(passingMarks, this.maxMarks);
        this.assessmentDate = requireAssessmentDate(assessmentDate);
    }

    public String getAssessmentId() {
        return assessmentId;
    }

    public String getAssessmentName() {
        return assessmentName;
    }

    public void setAssessmentName(String assessmentName) {
        this.assessmentName = requireNonBlank(assessmentName, "assessmentName");
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = requireSubject(subject);
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(double maxMarks) {
        double validatedMaxMarks = requireValidMaxMarks(maxMarks);
        if (passingMarks > validatedMaxMarks) {
            throw new IllegalArgumentException("maxMarks must not be less than passingMarks.");
        }
        this.maxMarks = validatedMaxMarks;
    }

    public double getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(double passingMarks) {
        this.passingMarks = requireValidPassingMarks(passingMarks, maxMarks);
    }

    public LocalDate getAssessmentDate() {
        return assessmentDate;
    }

    public void setAssessmentDate(LocalDate assessmentDate) {
        this.assessmentDate = requireAssessmentDate(assessmentDate);
    }

    @Override
    public String toString() {
        return "Assessment{assessmentId='" + assessmentId + "', assessmentName='" + assessmentName
                + "', subject=" + subject + ", maxMarks=" + maxMarks + ", passingMarks="
                + passingMarks + ", assessmentDate=" + assessmentDate + "}";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value;
    }

    private static Subject requireSubject(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("subject must not be null.");
        }
        return subject;
    }

    private static double requireValidMaxMarks(double maxMarks) {
        if (!Double.isFinite(maxMarks) || maxMarks <= 0) {
            throw new IllegalArgumentException("maxMarks must be finite and greater than zero.");
        }
        return maxMarks;
    }

    private static double requireValidPassingMarks(double passingMarks, double maxMarks) {
        if (!Double.isFinite(passingMarks) || passingMarks < 0 || passingMarks > maxMarks) {
            throw new IllegalArgumentException(
                    "passingMarks must be finite, non-negative, and not exceed maxMarks.");
        }
        return passingMarks;
    }

    private static LocalDate requireAssessmentDate(LocalDate assessmentDate) {
        if (assessmentDate == null) {
            throw new IllegalArgumentException("assessmentDate must not be null.");
        }
        return assessmentDate;
    }
}
