package com.acadexa.service;

import com.acadexa.exception.AssessmentNotFoundException;
import com.acadexa.exception.InvalidMarksException;
import com.acadexa.exception.StudentNotFoundException;
import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Manages marks records and validates their related database entities.
 */
public class MarksService {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final AssessmentRepository assessmentRepository;

    /**
     * Creates a marks service with its repository dependencies.
     *
     * @param marksRepository the repository used to access marks records
     * @param studentRepository the repository used to verify students
     * @param assessmentRepository the repository used to verify assessments
     */
    public MarksService(
            MarksRepository marksRepository,
            StudentRepository studentRepository,
            AssessmentRepository assessmentRepository) {
        this.marksRepository = ValidationUtil.requireNotNull(marksRepository, "marksRepository");
        this.studentRepository = ValidationUtil.requireNotNull(studentRepository, "studentRepository");
        this.assessmentRepository =
                ValidationUtil.requireNotNull(assessmentRepository, "assessmentRepository");
    }

    /**
     * Validates and adds a marks record.
     *
     * @param marks the marks record to add
     * @throws SQLException if a database operation fails or a duplicate violates a database constraint
     * @throws IllegalArgumentException if the marks record is invalid
     * @throws StudentNotFoundException if the student does not exist
     * @throws AssessmentNotFoundException if the assessment does not exist
     * @throws InvalidMarksException if the marks exceed the assessment maximum
     */
    public void addMarks(Marks marks) throws SQLException {
        Marks validatedMarks = validateAndResolveRelations(marks);
        try {
            marksRepository.addMarks(validatedMarks);
        } catch (SQLException exception) {
            throw translateDuplicateKey(exception);
        }
    }

    /**
     * Retrieves all marks records from the repository.
     *
     * @return all marks records
     * @throws SQLException if the database query fails
     */
    public List<Marks> getAllMarks() throws SQLException {
        return marksRepository.getAllMarks();
    }

    /**
     * Retrieves marks records for an existing student.
     *
     * @param studentId the ID of the student whose marks to retrieve
     * @return the student's marks records
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the student ID is null or blank
     * @throws StudentNotFoundException if the student does not exist
     */
    public List<Marks> getMarksByStudentId(String studentId) throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        Optional<Student> student = studentRepository.findStudentById(validatedStudentId);
        if (student.isEmpty()) {
            throw new StudentNotFoundException("No student found with ID '" + validatedStudentId + "'.");
        }
        return marksRepository.getMarksByStudentId(student.get().getStudentId());
    }

    /**
     * Validates and updates an existing marks record.
     *
     * @param marks the marks record containing the updated information
     * @throws SQLException if a database operation fails or a duplicate violates a database constraint
     * @throws IllegalArgumentException if the marks record is invalid
     * @throws StudentNotFoundException if the student does not exist
     * @throws AssessmentNotFoundException if the assessment does not exist
     * @throws InvalidMarksException if the marks exceed the assessment maximum
     */
    public void updateMarks(Marks marks) throws SQLException {
        Marks validatedMarks = validateAndResolveRelations(marks);
        try {
            marksRepository.updateMarks(validatedMarks);
        } catch (SQLException exception) {
            throw translateDuplicateKey(exception);
        }
    }

    /**
     * Deletes a marks record by its ID.
     *
     * @param marksId the ID of the marks record to delete
     * @throws SQLException if the database operation fails or no record has the ID
     * @throws IllegalArgumentException if the marks ID is null or blank
     */
    public void deleteMarks(String marksId) throws SQLException {
        String validatedMarksId = ValidationUtil.requireNonBlank(marksId, "marksId");
        marksRepository.deleteMarks(validatedMarksId);
    }

    private Marks validateAndResolveRelations(Marks marks) throws SQLException {
        ValidationUtil.requireNotNull(marks, "marks");
        String marksId = ValidationUtil.requireNonBlank(marks.getMarksId(), "marksId");
        Student suppliedStudent = ValidationUtil.requireNotNull(marks.getStudent(), "student");
        Assessment suppliedAssessment = ValidationUtil.requireNotNull(marks.getAssessment(), "assessment");
        String studentId = ValidationUtil.requireNonBlank(suppliedStudent.getStudentId(), "studentId");
        String assessmentId =
                ValidationUtil.requireNonBlank(suppliedAssessment.getAssessmentId(), "assessmentId");
        double marksObtained =
                ValidationUtil.requireNonNegativeFinite(marks.getMarksObtained(), "marksObtained");

        Optional<Student> student = studentRepository.findStudentById(studentId);
        if (student.isEmpty()) {
            throw new StudentNotFoundException("No student found with ID '" + studentId + "'.");
        }

        Optional<Assessment> assessment = assessmentRepository.findAssessmentById(assessmentId);
        if (assessment.isEmpty()) {
            throw new AssessmentNotFoundException("No assessment found with ID '" + assessmentId + "'.");
        }

        double maxMarks = ValidationUtil.requirePositiveFinite(
                assessment.get().getMaxMarks(), "maxMarks");
        if (marksObtained > maxMarks) {
            throw new InvalidMarksException("marksObtained must not exceed the assessment maximum.");
        }

        return new Marks(marksId, student.get(), assessment.get(), marksObtained);
    }

    private static SQLException translateDuplicateKey(SQLException exception) {
        if (isDuplicateKeyViolation(exception)) {
            return new SQLException(
                    "The marks record conflicts with a database uniqueness constraint.", exception);
        }
        return exception;
    }

    private static boolean isDuplicateKeyViolation(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            if (current.getErrorCode() == 1062 || "23505".equals(current.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
