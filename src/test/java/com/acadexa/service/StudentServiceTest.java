package com.acadexa.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;

import com.acadexa.exception.DuplicateStudentException;
import com.acadexa.exception.StudentNotFoundException;
import com.acadexa.model.Student;
import com.acadexa.repository.StudentRepository;

public class StudentServiceTest {

    private TestStudentService studentService;

    @Before
    public void setUp() {
        studentService = new TestStudentService(new TestStudentRepository());
    }

    @Test
    public void addStudentStoresAValidStudent() {
        studentService.addStudent("S001", "Aarav Sharma", "aarav@example.test", "Science", 2);

        assertEquals(1, studentService.getAllStudents().size());
        Student student = studentService.findStudentById("S001");
        assertEquals("S001", student.getStudentId());
        assertEquals("Aarav Sharma", student.getName());
        assertEquals("aarav@example.test", student.getEmail());
        assertEquals("Science", student.getDepartment());
        assertEquals(2, student.getSemester());
    }

    @Test(expected = DuplicateStudentException.class)
    public void addStudentRejectsDuplicateId() {
        addSampleStudent("S001", "Aarav Sharma");

        addSampleStudent("S001", "Another Student");
    }

    @Test(expected = DuplicateStudentException.class)
    public void addStudentRejectsDuplicateIdIgnoringCase() {
        addSampleStudent("S001", "Aarav Sharma");

        addSampleStudent("s001", "Another Student");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addStudentRejectsBlankId() {
        studentService.addStudent("  ", "Aarav Sharma", "aarav@example.test", "Science", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addStudentRejectsBlankName() {
        studentService.addStudent("S001", "  ", "aarav@example.test", "Science", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addStudentRejectsBlankEmail() {
        studentService.addStudent("S001", "Aarav Sharma", " ", "Science", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addStudentRejectsInvalidSemester() {
        studentService.addStudent("S001", "Aarav Sharma", "aarav@example.test", "Science", 0);
    }

    @Test
    public void getAllStudentsReturnsStudentsInAddedOrder() {
        addSampleStudent("S001", "Aarav Sharma");
        addSampleStudent("S002", "Mira Shah");

        List<Student> students = studentService.getAllStudents();

        assertEquals(2, students.size());
        assertEquals("S001", students.get(0).getStudentId());
        assertEquals("S002", students.get(1).getStudentId());
    }

    @Test
    public void getAllStudentsReturnsAnEmptyListWhenNoStudentsExist() {
        assertTrue(studentService.getAllStudents().isEmpty());
    }

    @Test
    public void modifyingStudentsReturnedByGetAllStudentsDoesNotChangeInternalCollection() {
        addSampleStudent("S001", "Aarav Sharma");
        List<Student> students = studentService.getAllStudents();

        try {
            students.clear();
        } catch (UnsupportedOperationException expected) {
            // An unmodifiable snapshot is also a valid implementation.
        }

        assertEquals(1, studentService.getAllStudents().size());
    }

    @Test
    public void findStudentByIdReturnsStudentWithExactId() {
        addSampleStudent("S001", "Aarav Sharma");
        Student expectedStudent = studentService.getAllStudents().get(0);

        assertSame(expectedStudent, studentService.findStudentById("S001"));
    }

    @Test
    public void findStudentByIdIgnoresIdLetterCase() {
        addSampleStudent("S001", "Aarav Sharma");

        assertEquals("S001", studentService.findStudentById("s001").getStudentId());
    }

    @Test(expected = StudentNotFoundException.class)
    public void findStudentByIdThrowsWhenStudentDoesNotExist() {
        studentService.findStudentById("S999");
    }

    @Test(expected = IllegalArgumentException.class)
    public void findStudentByIdRejectsBlankSearchInput() {
        studentService.findStudentById(" ");
    }

    @Test
    public void searchStudentsByNameMatchesCaseInsensitivePartialText() {
        addSampleStudent("S001", "Aarav Sharma");
        addSampleStudent("S002", "Aarav Mehta");
        addSampleStudent("S003", "Mira Shah");

        List<Student> matches = studentService.searchStudentsByName("aAr");

        assertEquals(2, matches.size());
        assertEquals("S001", matches.get(0).getStudentId());
        assertEquals("S002", matches.get(1).getStudentId());
    }

    @Test
    public void searchStudentsByNameReturnsEmptyListWhenThereAreNoMatches() {
        addSampleStudent("S001", "Aarav Sharma");

        assertTrue(studentService.searchStudentsByName("Mira").isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void searchStudentsByNameRejectsBlankSearchInput() {
        studentService.searchStudentsByName("  ");
    }

    @Test
    public void updateStudentChangesDetailsAndKeepsOriginalId() {
        addSampleStudent("S001", "Aarav Sharma");
        Student originalStudent = studentService.findStudentById("S001");

        studentService.updateStudent("s001", "Aarav Patel", "aarav.patel@example.test", "Arts", 3);

        Student updatedStudent = studentService.findStudentById("S001");
        assertSame(originalStudent, updatedStudent);
        assertEquals("S001", updatedStudent.getStudentId());
        assertEquals("Aarav Patel", updatedStudent.getName());
        assertEquals("aarav.patel@example.test", updatedStudent.getEmail());
        assertEquals("Arts", updatedStudent.getDepartment());
        assertEquals(3, updatedStudent.getSemester());
    }

    @Test(expected = StudentNotFoundException.class)
    public void updateStudentThrowsWhenStudentDoesNotExist() {
        studentService.updateStudent("S999", "Aarav Sharma", "aarav@example.test", "Science", 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateStudentRejectsBlankId() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.updateStudent(" ", "Aarav Patel", "aarav@example.test", "Arts", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateStudentRejectsBlankName() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.updateStudent("S001", " ", "aarav@example.test", "Arts", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateStudentRejectsBlankEmail() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.updateStudent("S001", "Aarav Patel", " ", "Arts", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateStudentRejectsBlankDepartment() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.updateStudent("S001", "Aarav Patel", "aarav@example.test", " ", 3);
    }

    @Test(expected = IllegalArgumentException.class)
    public void updateStudentRejectsInvalidSemester() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.updateStudent("S001", "Aarav Patel", "aarav@example.test", "Arts", 0);
    }

    @Test
    public void deleteStudentRemovesTheMatchingStudent() {
        addSampleStudent("S001", "Aarav Sharma");

        studentService.deleteStudent("s001");

        assertTrue(studentService.getAllStudents().isEmpty());
    }

    @Test(expected = StudentNotFoundException.class)
    public void deleteStudentThrowsWhenStudentDoesNotExist() {
        studentService.deleteStudent("S999");
    }

    @Test
    public void deleteStudentDoesNotAffectOtherStudents() {
        addSampleStudent("S001", "Aarav Sharma");
        addSampleStudent("S002", "Mira Shah");

        studentService.deleteStudent("S001");

        List<Student> remainingStudents = studentService.getAllStudents();
        assertEquals(1, remainingStudents.size());
        assertEquals("S002", remainingStudents.get(0).getStudentId());
    }

    private void addSampleStudent(String studentId, String name) {
        studentService.addStudent(
                studentId, name, studentId + "@example.test", "Science", 2);
    }

    private static final class TestStudentService extends StudentService {

        private TestStudentService(StudentRepository studentRepository) {
            super(studentRepository);
        }

        @Override
        public void addStudent(String studentId, String name, String email, String department, int semester) {
            try {
                super.addStudent(studentId, name, email, department, semester);
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }

        @Override
        public List<Student> getAllStudents() {
            try {
                return super.getAllStudents();
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }

        @Override
        public Student findStudentById(String studentId) {
            try {
                return super.findStudentById(studentId);
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }

        @Override
        public List<Student> searchStudentsByName(String name) {
            try {
                return super.searchStudentsByName(name);
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }

        @Override
        public void updateStudent(
                String studentId, String name, String email, String department, int semester) {
            try {
                super.updateStudent(studentId, name, email, department, semester);
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }

        @Override
        public void deleteStudent(String studentId) {
            try {
                super.deleteStudent(studentId);
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        }
    }

    private static final class TestStudentRepository extends StudentRepository {

        private final List<Student> students = new ArrayList<>();

        @Override
        public void addStudent(Student student) {
            students.add(student);
        }

        @Override
        public List<Student> getAllStudents() {
            return List.copyOf(students);
        }

        @Override
        public Optional<Student> findStudentById(String studentId) {
            return students.stream()
                    .filter(student -> student.getStudentId().equalsIgnoreCase(studentId))
                    .findFirst();
        }

        @Override
        public void updateStudent(Student student) throws SQLException {
            Student existingStudent = findStudentById(student.getStudentId())
                    .orElseThrow(() -> new SQLException("Student was not found."));
            existingStudent.setName(student.getName());
            existingStudent.setEmail(student.getEmail());
            existingStudent.setDepartment(student.getDepartment());
            existingStudent.setSemester(student.getSemester());
        }

        @Override
        public void deleteStudent(String studentId) throws SQLException {
            boolean removed = students.removeIf(
                    student -> student.getStudentId().equalsIgnoreCase(studentId));
            if (!removed) {
                throw new SQLException("Student was not found.");
            }
        }
    }
}
