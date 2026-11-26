package com.acadexa.service;

import com.acadexa.exception.SubjectNotFoundException;
import com.acadexa.model.Subject;
import com.acadexa.repository.SubjectRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Manages subject records through the database repository.
 */
public class SubjectService {

    private final SubjectRepository subjectRepository;

    /**
     * Creates a subject service with its repository dependency.
     *
     * @param subjectRepository the repository used to access subject records
     */
    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = ValidationUtil.requireNotNull(subjectRepository, "subjectRepository");
    }

    /**
     * Validates and adds a subject.
     *
     * @param subject the subject to add
     * @throws SQLException if the database insert fails
     * @throws IllegalArgumentException if the subject or any of its values is invalid
     */
    public void addSubject(Subject subject) throws SQLException {
        validateSubject(subject);
        subjectRepository.addSubject(subject);
    }

    /**
     * Retrieves all subjects from the repository.
     *
     * @return all registered subjects
     * @throws SQLException if the database query fails
     */
    public List<Subject> getAllSubjects() throws SQLException {
        return subjectRepository.getAllSubjects();
    }

    /**
     * Finds a subject by its ID.
     *
     * @param subjectId the ID to search for
     * @return the matching subject
     * @throws SQLException if the database query fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws SubjectNotFoundException if no subject has the specified ID
     */
    public Subject findSubjectById(String subjectId) throws SQLException {
        String validatedSubjectId = ValidationUtil.requireNonBlank(subjectId, "subjectId");
        Optional<Subject> subject = subjectRepository.findSubjectById(validatedSubjectId);
        if (subject.isEmpty()) {
            throw new SubjectNotFoundException(
                    "No subject found with ID '" + validatedSubjectId + "'.");
        }
        return subject.get();
    }

    /**
     * Updates an existing subject.
     *
     * @param subject the subject containing the updated information
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the subject or any of its values is invalid
     * @throws SubjectNotFoundException if no subject has the specified ID
     */
    public void updateSubject(Subject subject) throws SQLException {
        validateSubject(subject);
        findSubjectById(subject.getSubjectId());
        subjectRepository.updateSubject(subject);
    }

    /**
     * Deletes a subject by its ID.
     *
     * @param subjectId the ID of the subject to delete
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws SubjectNotFoundException if no subject has the specified ID
     */
    public void deleteSubject(String subjectId) throws SQLException {
        Subject subject = findSubjectById(subjectId);
        subjectRepository.deleteSubject(subject.getSubjectId());
    }

    private static void validateSubject(Subject subject) {
        ValidationUtil.requireNotNull(subject, "subject");
        ValidationUtil.requireNonBlank(subject.getSubjectId(), "subjectId");
        ValidationUtil.requireNonBlank(subject.getSubjectCode(), "subjectCode");
        ValidationUtil.requireNonBlank(subject.getSubjectName(), "subjectName");
        ValidationUtil.requirePositive(subject.getCredits(), "credits");
    }
}
