package com.acadexa.service;

import com.acadexa.exception.DuplicateStudentException;
import com.acadexa.exception.StudentNotFoundException;
import com.acadexa.model.Student;
import com.acadexa.repository.StudentRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Manages student records through the database repository.
 */
public class StudentService {

    private final StudentRepository studentRepository;

    /**
     * Creates a student service with its repository dependency.
     *
     * @param studentRepository the repository used to access student records
     */
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = ValidationUtil.requireNotNull(studentRepository, "studentRepository");
    }

    /**
     * Validates and adds a student unless an ID already exists.
     *
     * @param studentId the student's unique identifier
     * @param name the student's name
     * @param email the student's email address
     * @param department the student's department
     * @param semester the student's current semester
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if any input is invalid
     * @throws DuplicateStudentException if the student ID already exists
     */
    public void addStudent(String studentId, String name, String email, String department, int semester)
            throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        String validatedName = ValidationUtil.requireNonBlank(name, "name");
        String validatedEmail = ValidationUtil.requireNonBlank(email, "email");
        String validatedDepartment = ValidationUtil.requireNonBlank(department, "department");
        int validatedSemester = ValidationUtil.requirePositive(semester, "semester");

        for (Student existingStudent : studentRepository.getAllStudents()) {
            if (existingStudent.getStudentId().equalsIgnoreCase(validatedStudentId)) {
                throw duplicateStudent(validatedStudentId);
            }
        }

        Student student = new Student(
                validatedStudentId, validatedName, validatedEmail, validatedDepartment, validatedSemester);
        try {
            studentRepository.addStudent(student);
        } catch (SQLException exception) {
            if (isDuplicateKeyViolation(exception)) {
                throw duplicateStudent(validatedStudentId);
            }
            throw exception;
        }
    }

    /**
     * Retrieves all students from the repository.
     *
     * @return all registered students
     * @throws SQLException if the database query fails
     */
    public List<Student> getAllStudents() throws SQLException {
        return studentRepository.getAllStudents();
    }

    /**
     * Finds a student by an exact, case-insensitive ID match.
     *
     * @param studentId the ID to search for
     * @return the matching student
     * @throws SQLException if the database query fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws StudentNotFoundException if no student has the specified ID
     */
    public Student findStudentById(String studentId) throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        Optional<Student> exactMatch = studentRepository.findStudentById(validatedStudentId);
        if (exactMatch.isPresent()) {
            return exactMatch.get();
        }

        for (Student student : studentRepository.getAllStudents()) {
            if (student.getStudentId().equalsIgnoreCase(validatedStudentId)) {
                return student;
            }
        }

        throw new StudentNotFoundException(
                "No student found with ID '" + validatedStudentId + "'.");
    }

    /**
     * Finds students whose names contain the search text, ignoring case.
     *
     * @param name the name text to search for
     * @return matching students, or an empty list if there are no matches
     * @throws SQLException if the database query fails
     * @throws IllegalArgumentException if the search text is null or blank
     */
    public List<Student> searchStudentsByName(String name) throws SQLException {
        String validatedName = ValidationUtil.requireNonBlank(name, "name");
        String normalizedName = validatedName.toLowerCase(Locale.ROOT);
        List<Student> matchingStudents = new ArrayList<>();

        for (Student student : studentRepository.getAllStudents()) {
            if (student.getName().toLowerCase(Locale.ROOT).contains(normalizedName)) {
                matchingStudents.add(student);
            }
        }

        return List.copyOf(matchingStudents);
    }

    /**
     * Updates the details of an existing student without changing the student's ID.
     *
     * @param studentId the ID of the student to update
     * @param name the student's updated name
     * @param email the student's updated email address
     * @param department the student's updated department
     * @param semester the student's updated semester
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if any input is invalid
     * @throws StudentNotFoundException if no student has the specified ID
     */
    public void updateStudent(String studentId, String name, String email, String department, int semester)
            throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        String validatedName = ValidationUtil.requireNonBlank(name, "name");
        String validatedEmail = ValidationUtil.requireNonBlank(email, "email");
        String validatedDepartment = ValidationUtil.requireNonBlank(department, "department");
        int validatedSemester = ValidationUtil.requirePositive(semester, "semester");

        Student existingStudent = findStudentById(validatedStudentId);
        Student updatedStudent = new Student(
                existingStudent.getStudentId(), validatedName, validatedEmail,
                validatedDepartment, validatedSemester);
        studentRepository.updateStudent(updatedStudent);
    }

    /**
     * Removes the student with the specified ID from the database.
     *
     * @param studentId the ID of the student to remove
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if the ID is null or blank
     * @throws StudentNotFoundException if no student has the specified ID
     */
    public void deleteStudent(String studentId) throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        Student studentToDelete = findStudentById(validatedStudentId);
        studentRepository.deleteStudent(studentToDelete.getStudentId());
    }

    private static DuplicateStudentException duplicateStudent(String studentId) {
        return new DuplicateStudentException(
                "A student with ID '" + studentId + "' already exists.");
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
