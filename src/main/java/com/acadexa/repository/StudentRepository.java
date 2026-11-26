package com.acadexa.repository;

import com.acadexa.model.Student;
import com.acadexa.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provides JDBC operations for students in the database.
 */
public class StudentRepository {

    /**
     * Inserts a student into the students table.
     *
     * @param student the student to insert
     * @throws SQLException if the insert fails
     */
    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_id, name, email, department, semester) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getName());
            statement.setString(3, student.getEmail());
            statement.setString(4, student.getDepartment());
            statement.setInt(5, student.getSemester());
            statement.executeUpdate();
        }
    }

    /**
     * Retrieves all students from the students table.
     *
     * @return an unmodifiable list of students
     * @throws SQLException if the query fails
     */
    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT student_id, name, email, department, semester FROM students";
        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                students.add(mapStudent(resultSet));
            }
        }

        return List.copyOf(students);
    }

    /**
     * Finds a student by their ID.
     *
     * @param studentId the ID of the student to find
     * @return the matching student, or an empty optional if no student is found
     * @throws SQLException if the query fails
     */
    public Optional<Student> findStudentById(String studentId) throws SQLException {
        String sql = "SELECT student_id, name, email, department, semester "
                + "FROM students WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapStudent(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Updates a student's name, email, department, and semester using their ID.
     *
     * @param student the student containing the updated information
     * @throws SQLException if the update fails or no student with the ID exists
     */
    public void updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, department = ?, semester = ? "
                + "WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getDepartment());
            statement.setInt(4, student.getSemester());
            statement.setString(5, student.getStudentId());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot update student: no student found with the supplied ID.");
            }
        }
    }

    /**
     * Deletes a student by their ID.
     *
     * @param studentId the ID of the student to delete
     * @throws SQLException if the deletion fails or no student with the ID exists
     */
    public void deleteStudent(String studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Cannot delete student: no student found with the supplied ID.");
            }
        }
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getString("student_id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("department"),
                resultSet.getInt("semester"));
    }
}
