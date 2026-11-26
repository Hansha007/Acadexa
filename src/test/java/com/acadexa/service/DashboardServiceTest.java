package com.acadexa.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.model.Subject;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.repository.SubjectRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class DashboardServiceTest {

    @Test
    public void calculatesCountsAverageAndStudentPerformanceBands() throws Exception {
        Subject subject = new Subject("SUB1", "SCI1", "Science", 3);
        Student below40 = new Student("S1", "Student One", "one@example.test", "Science", 1);
        Student moderate40 = new Student("S2", "Student Two", "two@example.test", "Science", 1);
        Student moderate59 = new Student("S3", "Student Three", "three@example.test", "Science", 1);
        Student atLeast60 = new Student("S4", "Student Four", "four@example.test", "Science", 1);
        Student withoutMarks = new Student("S5", "Student Five", "five@example.test", "Science", 1);

        Assessment assessment1 = assessment("A1", subject, 1);
        Assessment assessment2 = assessment("A2", subject, 2);
        Assessment assessment3 = assessment("A3", subject, 3);
        Assessment assessment4 = assessment("A4", subject, 4);
        List<Marks> marks = List.of(
                new Marks("M1", below40, assessment1, 39.99),
                new Marks("M2", moderate40, assessment2, 40),
                new Marks("M3", moderate59, assessment3, 59.99),
                new Marks("M4", atLeast60, assessment4, 60));

        DashboardService service = dashboardService(
                List.of(below40, moderate40, moderate59, atLeast60, withoutMarks),
                List.of(subject),
                List.of(assessment1, assessment2, assessment3, assessment4),
                marks);

        DashboardService.DashboardStatistics statistics = service.getDashboardStatistics();

        assertEquals(5, statistics.totalStudents());
        assertEquals(1, statistics.totalSubjects());
        assertEquals(4, statistics.totalAssessments());
        assertEquals(4, statistics.totalMarksRecords());
        assertEquals(4, statistics.studentsWithMarks());
        assertEquals(1, statistics.studentsBelow40Percent());
        assertEquals(2, statistics.studentsBetween40AndBelow60Percent());
        assertEquals(1, statistics.studentsAtLeast60Percent());
        assertTrue(statistics.overallClassAveragePercentage().isPresent());
        assertEquals(
                (39.99 + 40 + 59.99 + 60) / 4,
                statistics.overallClassAveragePercentage().getAsDouble(),
                0.0001);
    }

    @Test
    public void handlesNoMarksWithoutCountingStudentsAsZeroPerformers() throws Exception {
        Student withoutMarks = new Student("S1", "Student One", "one@example.test", "Science", 1);
        DashboardService service = dashboardService(
                List.of(withoutMarks), List.of(), List.of(), List.of());

        DashboardService.DashboardStatistics statistics = service.getDashboardStatistics();

        assertEquals(1, statistics.totalStudents());
        assertEquals(0, statistics.totalMarksRecords());
        assertEquals(0, statistics.studentsWithMarks());
        assertEquals(0, statistics.studentsBelow40Percent());
        assertEquals(0, statistics.studentsBetween40AndBelow60Percent());
        assertEquals(0, statistics.studentsAtLeast60Percent());
        assertFalse(statistics.overallClassAveragePercentage().isPresent());
    }

    @Test
    public void averagesStudentAggregatePercentagesInsteadOfIndividualResults() throws Exception {
        Subject subject = new Subject("SUB1", "SCI1", "Science", 3);
        Student highPerformer = new Student("S1", "Student One", "one@example.test", "Science", 1);
        Student lowPerformer = new Student("S2", "Student Two", "two@example.test", "Science", 1);
        Student withoutMarks = new Student("S3", "Student Three", "three@example.test", "Science", 1);
        Assessment highAssessment = assessment("A1", subject, 1);
        Assessment lowAssessment1 = assessment("A2", subject, 2);
        Assessment lowAssessment2 = assessment("A3", subject, 3);

        DashboardService service = dashboardService(
                List.of(highPerformer, lowPerformer, withoutMarks),
                List.of(subject),
                List.of(highAssessment, lowAssessment1, lowAssessment2),
                List.of(
                        new Marks("M1", highPerformer, highAssessment, 100),
                        new Marks("M2", lowPerformer, lowAssessment1, 0),
                        new Marks("M3", lowPerformer, lowAssessment2, 0)));

        DashboardService.DashboardStatistics statistics = service.getDashboardStatistics();

        assertEquals(2, statistics.studentsWithMarks());
        assertEquals(50, statistics.overallClassAveragePercentage().getAsDouble(), 0.0001);
        assertEquals(1, statistics.studentsBelow40Percent());
        assertEquals(0, statistics.studentsBetween40AndBelow60Percent());
        assertEquals(1, statistics.studentsAtLeast60Percent());
    }

    private static Assessment assessment(String assessmentId, Subject subject, int day) {
        return new Assessment(
                assessmentId,
                "Assessment " + assessmentId,
                subject,
                100,
                0,
                LocalDate.of(2026, 1, day));
    }

    private static DashboardService dashboardService(
            List<Student> students,
            List<Subject> subjects,
            List<Assessment> assessments,
            List<Marks> marks) {
        return new DashboardService(
                new StudentRepository() {
                    @Override
                    public List<Student> getAllStudents() {
                        return students;
                    }
                },
                new SubjectRepository() {
                    @Override
                    public List<Subject> getAllSubjects() {
                        return subjects;
                    }
                },
                new AssessmentRepository() {
                    @Override
                    public List<Assessment> getAllAssessments() {
                        return assessments;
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
