package com.acadexa.model;

/**
 * Represents marks obtained by a student in a particular assessment.
 */
public class Marks {

    private final String marksId;
    private Student student;
    private Assessment assessment;
    private double marksObtained;

    /**
     * Creates a marks record after validating its student, assessment, and score.
     *
     * @param marksId the marks record's unique identifier
     * @param student the student who received the marks
     * @param assessment the assessment being recorded
     * @param marksObtained the marks received
     * @throws IllegalArgumentException if any value is invalid
     */
    public Marks(String marksId, Student student, Assessment assessment, double marksObtained) {
        this.marksId = requireNonBlank(marksId, "marksId");
        this.student = requireStudent(student);
        this.assessment = requireAssessment(assessment);
        this.marksObtained = requireValidMarks(marksObtained, this.assessment);
    }

    public String getMarksId() {
        return marksId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = requireStudent(student);
    }

    public Assessment getAssessment() {
        return assessment;
    }

    public void setAssessment(Assessment assessment) {
        Assessment validatedAssessment = requireAssessment(assessment);
        requireValidMarks(marksObtained, validatedAssessment);
        this.assessment = validatedAssessment;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(double marksObtained) {
        this.marksObtained = requireValidMarks(marksObtained, assessment);
    }

    @Override
    public String toString() {
        return "Marks{marksId='" + marksId + "', assessmentId='"
                + assessment.getAssessmentId() + "', marksObtained=" + marksObtained + "}";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value;
    }

    private static Student requireStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null.");
        }
        return student;
    }

    private static Assessment requireAssessment(Assessment assessment) {
        if (assessment == null) {
            throw new IllegalArgumentException("assessment must not be null.");
        }
        return assessment;
    }

    private static double requireValidMarks(double marksObtained, Assessment assessment) {
        if (!Double.isFinite(marksObtained) || marksObtained < 0
                || marksObtained > assessment.getMaxMarks()) {
            throw new IllegalArgumentException(
                    "marksObtained must be finite, non-negative, and not exceed the assessment maximum.");
        }
        return marksObtained;
    }
}
