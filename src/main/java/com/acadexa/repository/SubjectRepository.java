package com.acadexa.repository;

import com.acadexa.model.Subject;
import com.acadexa.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides JDBC operations for subjects in the database.
 */
public class SubjectRepository {

    /**
     * Inserts a subject into the subjects table.
     *
     * @param subject the subject to insert
     * @throws SQLException if the insert fails
     */
    public void addSubject(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (subject_id, subject_code, subject_name, credits) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getSubjectId());
            statement.setString(2, subject.getSubjectCode());
            statement.setString(3, subject.getSubjectName());
            statement.setInt(4, subject.getCredits());
            statement.executeUpdate();
        }
    }

    /**
     * Retrieves all subjects from the subjects table.
     *
     * @return an unmodifiable list of subjects
     * @throws SQLException if the query fails
     */
    public List<Subject> getAllSubjects() throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, credits FROM subjects";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                subjects.add(mapSubject(resultSet));
            }
        }

        return List.copyOf(subjects);
    }

    /**
     * Finds a subject by its ID.
     *
     * @param subjectId the ID of the subject to find
     * @return the matching subject, or an empty optional if no subject is found
     * @throws SQLException if the query fails
     */
    public Optional<Subject> findSubjectById(String subjectId) throws SQLException {
        String sql = "SELECT subject_id, subject_code, subject_name, credits "
                + "FROM subjects WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subjectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSubject(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Updates a subject's code, name, and credits using its ID.
     *
     * @param subject the subject containing the updated information
     * @throws SQLException if the update fails or no subject with the ID exists
     */
    public void updateSubject(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET subject_code = ?, subject_name = ?, credits = ? "
                + "WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getSubjectCode());
            statement.setString(2, subject.getSubjectName());
            statement.setInt(3, subject.getCredits());
            statement.setString(4, subject.getSubjectId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot update subject: no subject found with the supplied ID.");
            }
        }
    }

    /**
     * Deletes a subject by its ID.
     *
     * @param subjectId the ID of the subject to delete
     * @throws SQLException if the deletion fails or no subject with the ID exists
     */
    public void deleteSubject(String subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subjectId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot delete subject: no subject found with the supplied ID.");
            }
        }
    }

    private static Subject mapSubject(ResultSet resultSet) throws SQLException {
        return new Subject(
                resultSet.getString("subject_id"),
                resultSet.getString("subject_code"),
                resultSet.getString("subject_name"),
                resultSet.getInt("credits"));
    }
}
