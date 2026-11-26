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

public class SparkServiceTest {

    @Test
    public void analyzesAllSubjectsIncludingThoseWithoutAssessmentsOrMarks() throws Exception {
        Subject biology = new Subject("SUB1", "BIO", "Biology", 3);
        Subject chemistry = new Subject("SUB2", "CHEM", "Chemistry", 3);
        Subject mathematics = new Subject("SUB3", "MATH", "Mathematics", 4);
        Subject physics = new Subject("SUB4", "PHYS", "Physics", 4);

        Assessment chemistryAssessment = assessment("A1", chemistry);
        Assessment mathematicsAssessment1 = assessment("A2", mathematics);
        Assessment mathematicsAssessment2 = assessment("A3", mathematics);
        Assessment physicsAssessment = assessment("A4", physics);
        Student student = new Student("S1", "Student One", "one@example.test", "Science", 1);

        List<Assessment> assessments = List.of(
                chemistryAssessment,
                mathematicsAssessment1,
                mathematicsAssessment2,
                physicsAssessment);
        List<Marks> marks = List.of(
                new Marks("M1", student, mathematicsAssessment1, 40),
                new Marks("M2", student, mathematicsAssessment2, 58),
                new Marks("M3", student, physicsAssessment, 50));
        SparkService service = sparkService(
                List.of(biology, chemistry, mathematics, physics),
                assessments,
                marks);

        List<SparkService.SubjectPerformance> results = service.analyzeSubjectPerformance();

        assertEquals(4, results.size());
        SparkService.SubjectPerformance biologyResult = results.get(0);
        assertEquals("Biology", biologyResult.subject().getSubjectName());
        assertEquals(0, biologyResult.assessmentCount());
        assertEquals(0, biologyResult.recordedResults());
        assertFalse(biologyResult.averagePercentage().isPresent());
        assertFalse(biologyResult.needsAttention());

        SparkService.SubjectPerformance chemistryResult = results.get(1);
        assertEquals("Chemistry", chemistryResult.subject().getSubjectName());
        assertEquals(1, chemistryResult.assessmentCount());
        assertEquals(0, chemistryResult.recordedResults());
        assertFalse(chemistryResult.averagePercentage().isPresent());

        SparkService.SubjectPerformance mathematicsResult = results.get(2);
        assertEquals(2, mathematicsResult.assessmentCount());
        assertEquals(2, mathematicsResult.recordedResults());
        assertTrue(mathematicsResult.averagePercentage().isPresent());
        assertEquals(49, mathematicsResult.averagePercentage().getAsDouble(), 0.0001);
        assertTrue(mathematicsResult.needsAttention());

        SparkService.SubjectPerformance physicsResult = results.get(3);
        assertEquals(1, physicsResult.assessmentCount());
        assertEquals(1, physicsResult.recordedResults());
        assertEquals(50, physicsResult.averagePercentage().getAsDouble(), 0.0001);
        assertFalse(physicsResult.needsAttention());
    }

    private static Assessment assessment(String assessmentId, Subject subject) {
        return new Assessment(
                assessmentId,
                "Assessment " + assessmentId,
                subject,
                100,
                40,
                LocalDate.of(2026, 5, 1));
    }

    private static SparkService sparkService(
            List<Subject> subjects,
            List<Assessment> assessments,
            List<Marks> marks) {
        return new SparkService(
                new StudentRepository(),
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
                },
                new SubjectRepository() {
                    @Override
                    public List<Subject> getAllSubjects() {
                        return subjects;
                    }
                });
    }
}
