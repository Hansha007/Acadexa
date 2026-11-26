package com.acadexa.service;

import com.acadexa.exception.AssessmentNotFoundException;
import com.acadexa.exception.InvalidMarksException;
import com.acadexa.exception.SubjectNotFoundException;
import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Subject;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.SubjectRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Manages assessment records and validates their subject and marks constraints.
 */
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final SubjectRepository subjectRepository;
    private final MarksRepository marksRepository;

    /**
     * Creates an assessment service with its repository dependencies.
     *
     * @param assessmentRepository the repository used to access assessments
     * @param subjectRepository the repository used to verify subjects
     * @param marksRepository the repository used to check recorded marks
     */
    public AssessmentService(
            AssessmentRepository assessmentRepository,
            SubjectRepository subjectRepository,
            MarksRepository marksRepository) {
        this.assessmentRepository =
                ValidationUtil.requireNotNull(assessmentRepository, "assessmentRepository");
        this.subjectRepository = ValidationUtil.requireNotNull(subjectRepository, "subjectRepository");
        this.marksRepository = ValidationUtil.requireNotNull(marksRepository, "marksRepository");
    }

    /**
     * Validates and adds an assessment.
     *
     * @param assessment the assessment to add
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the assessment values are invalid
     * @throws SubjectNotFoundException if the assessment's subject does not exist
     */
    public void addAssessment(Assessment assessment) throws SQLException {
        validateAssessment(assessment);
        ensureSubjectExists(assessment.getSubject());
        assessmentRepository.addAssessment(assessment);
    }

    /**
     * Retrieves all assessments from the repository.
     *
     * @return all registered assessments
     * @throws SQLException if the database query fails
     */
    public List<Assessment> getAllAssessments() throws SQLException {
        return assessmentRepository.getAllAssessments();
    }

    /**
     * Finds an assessment by its ID.
     *
     * @param assessmentId the ID to search for
     * @return the matching assessment
     * @throws SQLException if the database query fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws AssessmentNotFoundException if no assessment has the specified ID
     */
    public Assessment findAssessmentById(String assessmentId) throws SQLException {
        String validatedAssessmentId = ValidationUtil.requireNonBlank(assessmentId, "assessmentId");
        Optional<Assessment> assessment =
                assessmentRepository.findAssessmentById(validatedAssessmentId);
        if (assessment.isEmpty()) {
            throw new AssessmentNotFoundException(
                    "No assessment found with ID '" + validatedAssessmentId + "'.");
        }
        return assessment.get();
    }

    /**
     * Updates an existing assessment after validating its subject and recorded marks.
     *
     * @param assessment the assessment containing the updated information
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the assessment values are invalid
     * @throws AssessmentNotFoundException if no assessment has the specified ID
     * @throws SubjectNotFoundException if the assessment's subject does not exist
     * @throws InvalidMarksException if the reduced maximum would invalidate recorded marks
     */
    public void updateAssessment(Assessment assessment) throws SQLException {
        validateAssessment(assessment);
        ensureSubjectExists(assessment.getSubject());
        Assessment existingAssessment = findAssessmentById(assessment.getAssessmentId());

        if (assessment.getMaxMarks() < existingAssessment.getMaxMarks()) {
            for (Marks marks : marksRepository.getAllMarks()) {
                if (marks.getAssessment().getAssessmentId().equals(assessment.getAssessmentId())
                        && marks.getMarksObtained() > assessment.getMaxMarks()) {
                    throw new InvalidMarksException(
                            "Cannot reduce the assessment maximum below marks already recorded.");
                }
            }
        }

        assessmentRepository.updateAssessment(assessment);
    }

    /**
     * Deletes an assessment by its ID.
     *
     * @param assessmentId the ID of the assessment to delete
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws AssessmentNotFoundException if no assessment has the specified ID
     */
    public void deleteAssessment(String assessmentId) throws SQLException {
        Assessment assessment = findAssessmentById(assessmentId);
        assessmentRepository.deleteAssessment(assessment.getAssessmentId());
    }

    private void ensureSubjectExists(Subject subject) throws SQLException {
        String subjectId = ValidationUtil.requireNonBlank(subject.getSubjectId(), "subjectId");
        Optional<Subject> existingSubject = subjectRepository.findSubjectById(subjectId);
        if (existingSubject.isEmpty()) {
            throw new SubjectNotFoundException("No subject found with ID '" + subjectId + "'.");
        }
    }

    private static void validateAssessment(Assessment assessment) {
        ValidationUtil.requireNotNull(assessment, "assessment");
        ValidationUtil.requireNonBlank(assessment.getAssessmentId(), "assessmentId");
        ValidationUtil.requireNonBlank(assessment.getAssessmentName(), "assessmentName");
        Subject subject = ValidationUtil.requireNotNull(assessment.getSubject(), "subject");
        ValidationUtil.requireNonBlank(subject.getSubjectId(), "subjectId");

        double maxMarks = ValidationUtil.requirePositiveFinite(assessment.getMaxMarks(), "maxMarks");
        double passingMarks =
                ValidationUtil.requireNonNegativeFinite(assessment.getPassingMarks(), "passingMarks");
        if (passingMarks > maxMarks) {
            throw new IllegalArgumentException("passingMarks must not exceed maxMarks.");
        }
        ValidationUtil.requireNotNull(assessment.getAssessmentDate(), "assessmentDate");
    }
}
