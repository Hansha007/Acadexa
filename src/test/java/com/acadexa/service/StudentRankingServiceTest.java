package com.acadexa.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.model.Subject;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class StudentRankingServiceTest {

    @Test
    public void ranksByPercentageAndUsesNameAndIdForTies() throws Exception {
        Subject subject = new Subject("SUB1", "SCI1", "Science", 3);
        Student aliceWithEarlierId = student("S1", "Alice");
        Student aliceWithLaterId = student("S2", "Alice");
        Student sarah = student("S3", "Sarah");
        Student bob = student("S4", "Bob");
        Student withoutMarks = student("S5", "No Marks");
        Assessment assessment = new Assessment(
                "A1", "Final", subject, 100, 40, LocalDate.of(2026, 5, 1));
        List<Marks> marks = List.of(
                new Marks("M1", aliceWithEarlierId, assessment, 80),
                new Marks("M2", aliceWithLaterId, assessment, 80),
                new Marks("M3", sarah, assessment, 80),
                new Marks("M4", bob, assessment, 70));

        StudentRankingService service = rankingService(
                List.of(aliceWithEarlierId, aliceWithLaterId, sarah, bob, withoutMarks),
                marks);

        List<StudentRankingService.StudentRanking> rankings = service.getStudentRankings();

        assertEquals(4, rankings.size());
        assertEquals("S1", rankings.get(0).student().getStudentId());
        assertEquals("S2", rankings.get(1).student().getStudentId());
        assertEquals("S3", rankings.get(2).student().getStudentId());
        assertEquals("S4", rankings.get(3).student().getStudentId());
        assertEquals(1, rankings.get(0).rank());
        assertEquals(1, rankings.get(1).rank());
        assertEquals(1, rankings.get(2).rank());
        assertEquals(4, rankings.get(3).rank());
        assertEquals(80, rankings.get(0).percentage(), 0.0001);
        assertEquals(70, rankings.get(3).percentage(), 0.0001);
        assertEquals(100, rankings.get(0).totalMaximumMarks(), 0.0001);
    }

    @Test
    public void returnsEmptyListWhenNoStudentsHaveRecordedMarks() throws Exception {
        Student student = student("S1", "Student One");
        StudentRankingService service = rankingService(List.of(student), List.of());

        assertTrue(service.getStudentRankings().isEmpty());
    }

    @Test
    public void includesARecordedZeroScoreButExcludesStudentsWithoutMarks() throws Exception {
        Subject subject = new Subject("SUB1", "SCI1", "Science", 3);
        Student zeroScore = student("S1", "Zero Score");
        Student withoutMarks = student("S2", "No Marks");
        Assessment assessment = new Assessment(
                "A1", "Final", subject, 100, 40, LocalDate.of(2026, 5, 1));
        StudentRankingService service = rankingService(
                List.of(zeroScore, withoutMarks),
                List.of(new Marks("M1", zeroScore, assessment, 0)));

        List<StudentRankingService.StudentRanking> rankings = service.getStudentRankings();

        assertEquals(1, rankings.size());
        assertEquals("S1", rankings.get(0).student().getStudentId());
        assertEquals(1, rankings.get(0).rank());
        assertEquals(0, rankings.get(0).percentage(), 0.0001);
    }

    private static Student student(String studentId, String name) {
        return new Student(studentId, name, studentId.toLowerCase() + "@example.test", "Science", 1);
    }

    private static StudentRankingService rankingService(List<Student> students, List<Marks> marks) {
        return new StudentRankingService(
                new StudentRepository() {
                    @Override
                    public List<Student> getAllStudents() {
                        return students;
                    }
                },
                new MarksRepository() {
                    @Override
                    public List<Marks> getAllMarks() {
                        return marks;
                    }
                });
    }
}
