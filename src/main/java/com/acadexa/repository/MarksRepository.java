package com.acadexa.repository;

import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Provides JDBC operations for student marks in the database.
 */
public class MarksRepository {

    /**
     * Inserts a marks record into the marks table.
     *
     * @param marks the marks record to insert
     * @throws SQLException if the insert fails
     */
    public void addMarks(Marks marks) throws SQLException {
        String sql = "INSERT INTO marks (marks_id, student_id, assessment_id, marks_obtained) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, marks.getMarksId());
            statement.setString(2, marks.getStudent().getStudentId());
            statement.setString(3, marks.getAssessment().getAssessmentId());
            statement.setDouble(4, marks.getMarksObtained());
            statement.executeUpdate();
        }
    }

    /**
     * Retrieves all marks records and their associated students and assessments.
     *
     * @return an unmodifiable list of marks records
     * @throws SQLException if the query fails or an associated record is missing
     */
    public List<Marks> getAllMarks() throws SQLException {
        return retrieveMarks(null, false);
    }

    /**
     * Finds a marks record by its ID.
     *
     * @param marksId the ID of the marks record to find
     * @return the matching marks record, or an empty optional if none is found
     * @throws SQLException if the query fails or an associated record is missing
     */
    public Optional<Marks> findMarksById(String marksId) throws SQLException {
        String sql = "SELECT marks_id, student_id, assessment_id, marks_obtained "
                + "FROM marks WHERE marks_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, marksId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String studentId = resultSet.getString("student_id");
                    String assessmentId = resultSet.getString("assessment_id");
                    Optional<Student> student = new StudentRepository().findStudentById(studentId);
                    Optional<Assessment> assessment =
                            new AssessmentRepository().findAssessmentById(assessmentId);

                    if (student.isEmpty() || assessment.isEmpty()) {
                        throw new SQLException("Marks record references a related record that was not found.");
                    }

                    return Optional.of(mapMarks(resultSet, student.get(), assessment.get()));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Retrieves marks records for a student.
     *
     * @param studentId the ID of the student whose marks to retrieve
     * @return an unmodifiable list of the student's marks records
     * @throws SQLException if the query fails or an associated record is missing
     */
    public List<Marks> getMarksByStudentId(String studentId) throws SQLException {
        return retrieveMarks(studentId, true);
    }

    /**
     * Updates a marks record's student, assessment, and score using its ID.
     *
     * @param marks the marks record containing the updated information
     * @throws SQLException if the update fails or no record with the ID exists
     */
    public void updateMarks(Marks marks) throws SQLException {
        String sql = "UPDATE marks SET student_id = ?, assessment_id = ?, marks_obtained = ? "
                + "WHERE marks_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, marks.getStudent().getStudentId());
            statement.setString(2, marks.getAssessment().getAssessmentId());
            statement.setDouble(3, marks.getMarksObtained());
            statement.setString(4, marks.getMarksId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot update marks: no marks record found with the supplied ID.");
            }
        }
    }

    /**
     * Deletes a marks record by its ID.
     *
     * @param marksId the ID of the marks record to delete
     * @throws SQLException if the deletion fails or no record with the ID exists
     */
    public void deleteMarks(String marksId) throws SQLException {
        String sql = "DELETE FROM marks WHERE marks_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, marksId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot delete marks: no marks record found with the supplied ID.");
            }
        }
    }

    private List<Marks> retrieveMarks(String studentId, boolean filterByStudent) throws SQLException {
        Map<String, Student> studentsById = new HashMap<>();
        for (Student student : new StudentRepository().getAllStudents()) {
            studentsById.put(student.getStudentId(), student);
        }

        Map<String, Assessment> assessmentsById = new HashMap<>();
        for (Assessment assessment : new AssessmentRepository().getAllAssessments()) {
            assessmentsById.put(assessment.getAssessmentId(), assessment);
        }

        String sql = "SELECT marks_id, student_id, assessment_id, marks_obtained FROM marks";
        if (filterByStudent) {
            sql += " WHERE student_id = ?";
        }
        List<Marks> marksRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (filterByStudent) {
                statement.setString(1, studentId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    marksRecords.add(mapMarks(resultSet, studentsById, assessmentsById));
                }
            }
        }

        return List.copyOf(marksRecords);
    }

    private static Marks mapMarks(
            ResultSet resultSet, Map<String, Student> studentsById,
            Map<String, Assessment> assessmentsById) throws SQLException {
        String studentId = resultSet.getString("student_id");
        String assessmentId = resultSet.getString("assessment_id");
        Student student = studentsById.get(studentId);
        Assessment assessment = assessmentsById.get(assessmentId);

        if (student == null || assessment == null) {
            throw new SQLException("Marks record references a related record that was not found.");
        }

        return mapMarks(resultSet, student, assessment);
    }

    private static Marks mapMarks(ResultSet resultSet, Student student, Assessment assessment)
            throws SQLException {
        return new Marks(
                resultSet.getString("marks_id"),
                student,
                assessment,
                resultSet.getDouble("marks_obtained"));
    }
}
