package com.acadexa.service;

import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranks students by their aggregate marks percentage.
 */
public class StudentRankingService {

    private static final Comparator<StudentScore> RANKING_COMPARATOR = new Comparator<>() {
        @Override
        public int compare(StudentScore left, StudentScore right) {
            int percentageOrder = Double.compare(right.percentage(), left.percentage());
            if (percentageOrder != 0) {
                return percentageOrder;
            }

            int nameOrder = String.CASE_INSENSITIVE_ORDER.compare(
                    left.student.getName(), right.student.getName());
            if (nameOrder != 0) {
                return nameOrder;
            }

            return left.student.getStudentId().compareTo(right.student.getStudentId());
        }
    };

    private final StudentRepository studentRepository;
    private final MarksRepository marksRepository;

    /**
     * Creates a ranking service with its repository dependencies.
     *
     * @param studentRepository the repository used to retrieve registered students
     * @param marksRepository the repository used to retrieve recorded marks
     */
    public StudentRankingService(
            StudentRepository studentRepository,
            MarksRepository marksRepository) {
        this.studentRepository = ValidationUtil.requireNotNull(studentRepository, "studentRepository");
        this.marksRepository = ValidationUtil.requireNotNull(marksRepository, "marksRepository");
    }

    /**
     * Calculates and ranks students with at least one recorded assessment result.
     * Students with equal aggregate percentages share a competition rank.
     *
     * @return an immutable ranking list, or an empty list when no students have marks
     * @throws SQLException if retrieving students or marks fails
     */
    public List<StudentRanking> getStudentRankings() throws SQLException {
        Map<String, StudentScore> scoresByStudentId = new HashMap<>();
        for (Student student : studentRepository.getAllStudents()) {
            scoresByStudentId.put(student.getStudentId(), new StudentScore(student));
        }

        for (Marks marks : marksRepository.getAllMarks()) {
            StudentScore score = scoresByStudentId.get(marks.getStudent().getStudentId());
            if (score != null) {
                score.add(marks.getMarksObtained(), marks.getAssessment().getMaxMarks());
            }
        }

        List<StudentScore> scores = new ArrayList<>();
        for (StudentScore score : scoresByStudentId.values()) {
            if (score.totalMaximumMarks > 0) {
                scores.add(score);
            }
        }
        scores.sort(RANKING_COMPARATOR);

        List<StudentRanking> rankings = new ArrayList<>();
        int previousRank = 0;
        double previousPercentage = Double.NaN;
        for (int index = 0; index < scores.size(); index++) {
            StudentScore score = scores.get(index);
            double percentage = score.percentage();
            int rank = index == 0 || Double.compare(percentage, previousPercentage) != 0
                    ? index + 1
                    : previousRank;

            rankings.add(new StudentRanking(
                    rank,
                    score.student,
                    score.totalMarksObtained,
                    score.totalMaximumMarks,
                    percentage));
            previousRank = rank;
            previousPercentage = percentage;
        }

        return List.copyOf(rankings);
    }

    /**
     * Represents one ranked student's aggregate assessment results.
     *
     * @param rank the student's competition rank, starting at 1
     * @param student the ranked student
     * @param totalMarksObtained the student's total marks obtained
     * @param totalMaximumMarks the total maximum marks available
     * @param percentage the aggregate performance percentage
     */
    public record StudentRanking(
            int rank,
            Student student,
            double totalMarksObtained,
            double totalMaximumMarks,
            double percentage) {
    }

    private static class StudentScore {

        private final Student student;
        private double totalMarksObtained;
        private double totalMaximumMarks;

        private StudentScore(Student student) {
            this.student = student;
        }

        private void add(double marksObtained, double maximumMarks) {
            totalMarksObtained += marksObtained;
            totalMaximumMarks += maximumMarks;
        }

        private double percentage() {
            return totalMarksObtained / totalMaximumMarks * 100;
        }
    }
}
