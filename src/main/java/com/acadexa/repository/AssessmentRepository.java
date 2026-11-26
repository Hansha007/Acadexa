package com.acadexa.repository;

import com.acadexa.model.Assessment;
import com.acadexa.model.Subject;
import com.acadexa.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Provides JDBC operations for assessments in the database.
 */
public class AssessmentRepository {

    /**
     * Inserts an assessment into the assessments table.
     *
     * @param assessment the assessment to insert
     * @throws SQLException if the insert fails
     */
    public void addAssessment(Assessment assessment) throws SQLException {
        String sql = "INSERT INTO assessments "
                + "(assessment_id, assessment_name, subject_id, max_marks, passing_marks, assessment_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assessment.getAssessmentId());
            statement.setString(2, assessment.getAssessmentName());
            statement.setString(3, assessment.getSubject().getSubjectId());
            statement.setDouble(4, assessment.getMaxMarks());
            statement.setDouble(5, assessment.getPassingMarks());
            statement.setDate(6, Date.valueOf(assessment.getAssessmentDate()));
            statement.executeUpdate();
        }
    }

    /**
     * Retrieves all assessments and their associated subjects.
     *
     * @return an unmodifiable list of assessments
     * @throws SQLException if the query fails or an assessment's subject is missing
     */
    public List<Assessment> getAllAssessments() throws SQLException {
        Map<String, Subject> subjectsById = new HashMap<>();
        for (Subject subject : new SubjectRepository().getAllSubjects()) {
            subjectsById.put(subject.getSubjectId(), subject);
        }

        String sql = "SELECT assessment_id, assessment_name, subject_id, max_marks, "
                + "passing_marks, assessment_date FROM assessments";
        List<Assessment> assessments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String subjectId = resultSet.getString("subject_id");
                Subject subject = subjectsById.get(subjectId);
                if (subject == null) {
                    throw new SQLException("Assessment references a subject that was not found.");
                }
                assessments.add(mapAssessment(resultSet, subject));
            }
        }

        return List.copyOf(assessments);
    }

    /**
     * Finds an assessment by its ID and retrieves its associated subject.
     *
     * @param assessmentId the ID of the assessment to find
     * @return the matching assessment, or an empty optional if no assessment is found
     * @throws SQLException if the query fails or the assessment's subject is missing
     */
    public Optional<Assessment> findAssessmentById(String assessmentId) throws SQLException {
        String sql = "SELECT assessment_id, assessment_name, subject_id, max_marks, "
                + "passing_marks, assessment_date FROM assessments WHERE assessment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assessmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String subjectId = resultSet.getString("subject_id");
                    Optional<Subject> subject = new SubjectRepository().findSubjectById(subjectId);
                    if (subject.isEmpty()) {
                        throw new SQLException("Assessment references a subject that was not found.");
                    }
                    return Optional.of(mapAssessment(resultSet, subject.get()));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Updates an assessment's name, subject, marks, and date using its ID.
     *
     * @param assessment the assessment containing the updated information
     * @throws SQLException if the update fails or no assessment with the ID exists
     */
    public void updateAssessment(Assessment assessment) throws SQLException {
        String sql = "UPDATE assessments SET assessment_name = ?, subject_id = ?, max_marks = ?, "
                + "passing_marks = ?, assessment_date = ? WHERE assessment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assessment.getAssessmentName());
            statement.setString(2, assessment.getSubject().getSubjectId());
            statement.setDouble(3, assessment.getMaxMarks());
            statement.setDouble(4, assessment.getPassingMarks());
            statement.setDate(5, Date.valueOf(assessment.getAssessmentDate()));
            statement.setString(6, assessment.getAssessmentId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "Cannot update assessment: no assessment found with the supplied ID.");
            }
        }
    }

    /**
     * Deletes an assessment by its ID.
     *
     * @param assessmentId the ID of the assessment to delete
     * @throws SQLException if the deletion fails or no assessment with the ID exists
     */
    public void deleteAssessment(String assessmentId) throws SQLException {
        String sql = "DELETE FROM assessments WHERE assessment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assessmentId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException(
                        "Cannot delete assessment: no assessment found with the supplied ID.");
            }
        }
    }

    private static Assessment mapAssessment(ResultSet resultSet, Subject subject) throws SQLException {
        Date assessmentDate = resultSet.getDate("assessment_date");
        if (assessmentDate == null) {
            throw new SQLException("Assessment is missing its assessment date.");
        }

        return new Assessment(
                resultSet.getString("assessment_id"),
                resultSet.getString("assessment_name"),
                subject,
                resultSet.getDouble("max_marks"),
                resultSet.getDouble("passing_marks"),
                assessmentDate.toLocalDate());
    }
}
