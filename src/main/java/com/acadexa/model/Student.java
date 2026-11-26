package com.acadexa.model;

/**
 * Represents a student and their basic academic information.
 */
public class Student {

    private final String studentId;
    private String name;
    private String email;
    private String department;
    private int semester;

    /**
     * Creates a student with validated identifying and academic information.
     *
     * @param studentId the student's unique identifier
     * @param name the student's name
     * @param email the student's email address
     * @param department the student's department
     * @param semester the student's current semester
     * @throws IllegalArgumentException if a required string is blank or semester is not positive
     */
    public Student(String studentId, String name, String email, String department, int semester) {
        this.studentId = requireNonBlank(studentId, "studentId");
        this.name = requireNonBlank(name, "name");
        this.email = requireNonBlank(email, "email");
        this.department = requireNonBlank(department, "department");
        this.semester = requirePositiveSemester(semester);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = requireNonBlank(email, "email");
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = requireNonBlank(department, "department");
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = requirePositiveSemester(semester);
    }

    @Override
    public String toString() {
        return "Student{department='" + department + "', semester=" + semester + "}";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank.");
        }
        return value;
    }

    private static int requirePositiveSemester(int semester) {
        if (semester <= 0) {
            throw new IllegalArgumentException("semester must be positive.");
        }
        return semester;
    }
}
