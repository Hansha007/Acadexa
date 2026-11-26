package com.acadexa.service;

import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.repository.SubjectRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Collects dashboard statistics from the Acadexa repositories.
 */
public class DashboardService {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final AssessmentRepository assessmentRepository;
    private final MarksRepository marksRepository;

    /**
     * Creates a dashboard service with its repository dependencies.
     *
     * @param studentRepository the repository used to retrieve students
     * @param subjectRepository the repository used to retrieve subjects
     * @param assessmentRepository the repository used to retrieve assessments
     * @param marksRepository the repository used to retrieve marks records
     */
    public DashboardService(
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            AssessmentRepository assessmentRepository,
            MarksRepository marksRepository) {
        this.studentRepository = ValidationUtil.requireNotNull(studentRepository, "studentRepository");
        this.subjectRepository = ValidationUtil.requireNotNull(subjectRepository, "subjectRepository");
        this.assessmentRepository =
                ValidationUtil.requireNotNull(assessmentRepository, "assessmentRepository");
        this.marksRepository = ValidationUtil.requireNotNull(marksRepository, "marksRepository");
    }

    /**
     * Retrieves record counts, the average of aggregate student percentages, and student risk bands.
     * Students without marks are excluded from the average and all risk-band counts.
     *
     * @return the current dashboard statistics
     * @throws SQLException if a repository operation fails
     */
    public DashboardStatistics getDashboardStatistics() throws SQLException {
        List<Student> students = studentRepository.getAllStudents();
        int totalSubjects = subjectRepository.getAllSubjects().size();
        int totalAssessments = assessmentRepository.getAllAssessments().size();
        List<Marks> marks = marksRepository.getAllMarks();

        Map<String, StudentScore> scoresByStudentId = new HashMap<>();
        for (Marks mark : marks) {
            double maximumMarks = mark.getAssessment().getMaxMarks();
            String studentId = mark.getStudent().getStudentId();
            StudentScore score = scoresByStudentId.computeIfAbsent(
                    studentId, ignored -> new StudentScore());
            score.add(mark.getMarksObtained(), maximumMarks);
        }

        int studentsWithMarks = 0;
        int studentsBelow40Percent = 0;
        int studentsBetween40AndBelow60Percent = 0;
        int studentsAtLeast60Percent = 0;
        double totalStudentPercentage = 0;
        for (Student student : students) {
            StudentScore score = scoresByStudentId.get(student.getStudentId());
            if (score == null || score.totalMaximumMarks == 0) {
                continue;
            }

            studentsWithMarks++;
            double percentage = score.percentage();
            totalStudentPercentage += percentage;
            if (percentage < 40) {
                studentsBelow40Percent++;
            } else if (percentage < 60) {
                studentsBetween40AndBelow60Percent++;
            } else {
                studentsAtLeast60Percent++;
            }
        }

        OptionalDouble overallClassAveragePercentage = studentsWithMarks == 0
                ? OptionalDouble.empty()
                : OptionalDouble.of(totalStudentPercentage / studentsWithMarks);

        return new DashboardStatistics(
                students.size(),
                totalSubjects,
                totalAssessments,
                marks.size(),
                studentsWithMarks,
                overallClassAveragePercentage,
                studentsBelow40Percent,
                studentsBetween40AndBelow60Percent,
                studentsAtLeast60Percent);
    }

    /**
     * Holds the dashboard totals and counts for each student performance band.
     *
     * @param totalStudents total registered students
     * @param totalSubjects total subjects
     * @param totalAssessments total assessments
     * @param totalMarksRecords total recorded marks
     * @param studentsWithMarks number of registered students with at least one marks record
     * @param overallClassAveragePercentage average of aggregate percentages for students with marks, if available
     * @param studentsBelow40Percent students whose overall percentage is below 40%
     * @param studentsBetween40AndBelow60Percent students whose overall percentage is at least 40% and below 60%
     * @param studentsAtLeast60Percent students whose overall percentage is at least 60%
     */
    public record DashboardStatistics(
            int totalStudents,
            int totalSubjects,
            int totalAssessments,
            int totalMarksRecords,
            int studentsWithMarks,
            OptionalDouble overallClassAveragePercentage,
            int studentsBelow40Percent,
            int studentsBetween40AndBelow60Percent,
            int studentsAtLeast60Percent) {
    }

    private static class StudentScore {

        private double totalMarksObtained;
        private double totalMaximumMarks;

        private void add(double marksObtained, double maximumMarks) {
            totalMarksObtained += marksObtained;
            totalMaximumMarks += maximumMarks;
        }

        private double percentage() {
            return totalMarksObtained / totalMaximumMarks * 100;
        }
    }
}
