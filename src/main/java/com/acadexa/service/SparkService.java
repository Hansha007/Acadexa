package com.acadexa.service;

import com.acadexa.exception.StudentNotFoundException;
import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.model.Subject;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.repository.SubjectRepository;
import com.acadexa.util.ValidationUtil;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Analyzes Acadexa records and produces transparent, rule-based academic insights.
 */
public class SparkService {

    private final StudentRepository studentRepository;
    private final AssessmentRepository assessmentRepository;
    private final MarksRepository marksRepository;
    private final SubjectRepository subjectRepository;

    /**
     * Creates SPARK with the repositories required for student and class analysis.
     *
     * @param studentRepository the repository used to retrieve students
     * @param assessmentRepository the repository used to retrieve assessments and subjects
     * @param marksRepository the repository used to retrieve marks
     * @param subjectRepository the repository used to retrieve all registered subjects
     */
    public SparkService(
            StudentRepository studentRepository,
            AssessmentRepository assessmentRepository,
            MarksRepository marksRepository,
            SubjectRepository subjectRepository) {
        this.studentRepository = ValidationUtil.requireNotNull(studentRepository, "studentRepository");
        this.assessmentRepository =
                ValidationUtil.requireNotNull(assessmentRepository, "assessmentRepository");
        this.marksRepository = ValidationUtil.requireNotNull(marksRepository, "marksRepository");
        this.subjectRepository = ValidationUtil.requireNotNull(subjectRepository, "subjectRepository");
    }

    /**
     * Calculates a student's total and assessment-wise performance.
     *
     * @param studentId the ID of the student to analyze
     * @return the student's performance report, including an empty result list when no marks exist
     * @throws SQLException if a repository operation fails
     * @throws IllegalArgumentException if the student ID is blank
     * @throws StudentNotFoundException if the student does not exist
     */
    public StudentPerformanceAnalysis analyzeStudentPerformance(String studentId) throws SQLException {
        String validatedStudentId = ValidationUtil.requireNonBlank(studentId, "studentId");
        Optional<Student> matchingStudent = studentRepository.findStudentById(validatedStudentId);
        if (matchingStudent.isEmpty()) {
            throw new StudentNotFoundException("No student found with ID '" + validatedStudentId + "'.");
        }

        Student student = matchingStudent.get();
        List<Marks> marks = marksRepository.getMarksByStudentId(student.getStudentId());
        List<AssessmentPerformance> assessmentResults = new ArrayList<>();
        double totalMarksObtained = 0;
        double totalMaximumMarks = 0;

        for (Marks mark : marks) {
            Assessment assessment = mark.getAssessment();
            double marksObtained = mark.getMarksObtained();
            double maximumMarks = assessment.getMaxMarks();
            double percentage = marksObtained / maximumMarks * 100;

            totalMarksObtained += marksObtained;
            totalMaximumMarks += maximumMarks;
            assessmentResults.add(new AssessmentPerformance(
                    assessment,
                    marksObtained,
                    percentage,
                    marksObtained >= assessment.getPassingMarks()));
        }

        assessmentResults.sort(Comparator
                .comparing((AssessmentPerformance result) -> result.assessment().getAssessmentDate())
                .thenComparing(result -> result.assessment().getAssessmentId()));

        return new StudentPerformanceAnalysis(
                student, assessmentResults, totalMarksObtained, totalMaximumMarks);
    }

    /**
     * Classifies a student's academic risk using overall percentage and passing marks.
     *
     * @param studentId the ID of the student to assess
     * @return the risk classification and its reasons
     * @throws SQLException if a repository operation fails
     * @throws IllegalArgumentException if the student ID is blank
     * @throws StudentNotFoundException if the student does not exist
     */
    public AcademicRiskReport detectAcademicRisk(String studentId) throws SQLException {
        StudentPerformanceAnalysis performance = analyzeStudentPerformance(studentId);
        OptionalDouble overallPercentage = performance.overallPercentage();

        if (overallPercentage.isEmpty()) {
            return new AcademicRiskReport(
                    performance,
                    RiskLevel.INSUFFICIENT_DATA,
                    false,
                    List.of("No marks are recorded, so a risk classification cannot be calculated."));
        }

        double percentage = overallPercentage.getAsDouble();
        RiskLevel riskLevel;
        String overallReason;
        if (percentage < 40) {
            riskLevel = RiskLevel.HIGH_RISK;
            overallReason = String.format(
                    Locale.ROOT, "Overall performance is %.2f%%, below the 40%% threshold.", percentage);
        } else if (percentage < 60) {
            riskLevel = RiskLevel.MODERATE_RISK;
            overallReason = String.format(
                    Locale.ROOT,
                    "Overall performance is %.2f%%, at least 40%% but below 60%%.",
                    percentage);
        } else {
            riskLevel = RiskLevel.LOW_RISK;
            overallReason = String.format(
                    Locale.ROOT, "Overall performance is %.2f%%, meeting the 60%% low-risk threshold.",
                    percentage);
        }

        List<String> reasons = new ArrayList<>();
        reasons.add(overallReason);
        boolean belowPassing = false;
        for (AssessmentPerformance result : performance.assessmentResults()) {
            if (!result.passed()) {
                belowPassing = true;
                reasons.add(String.format(
                        Locale.ROOT,
                        "Below passing marks in %s: %.2f obtained; %.2f required.",
                        result.assessment().getAssessmentName(),
                        result.marksObtained(),
                        result.assessment().getPassingMarks()));
            }
        }

        return new AcademicRiskReport(
                performance,
                riskLevel,
                riskLevel != RiskLevel.LOW_RISK || belowPassing,
                reasons);
    }

    /**
     * Compares consecutive assessment percentages in assessment-date order.
     *
     * @param studentId the ID of the student to analyze
     * @return chronological results, consecutive comparisons, and the overall trend
     * @throws SQLException if a repository operation fails
     * @throws IllegalArgumentException if the student ID is blank
     * @throws StudentNotFoundException if the student does not exist
     */
    public PerformanceTrendReport analyzePerformanceTrend(String studentId) throws SQLException {
        return calculatePerformanceTrend(analyzeStudentPerformance(studentId));
    }

    /**
     * Generates rule-based recommendations from passing results, overall performance, and trend.
     *
     * @param studentId the ID of the student to assess
     * @return an unmodifiable list of recommendations
     * @throws SQLException if a repository operation fails
     * @throws IllegalArgumentException if the student ID is blank
     * @throws StudentNotFoundException if the student does not exist
     */
    public List<String> getPersonalizedRecommendations(String studentId) throws SQLException {
        StudentPerformanceAnalysis performance = analyzeStudentPerformance(studentId);
        if (performance.assessmentResults().isEmpty()) {
            return List.of(
                    "No marks are recorded yet. Recommendations will be available after results are entered.");
        }

        List<String> recommendations = new ArrayList<>();
        boolean hasBelowPassingResult = performance.assessmentResults().stream()
                .anyMatch(result -> !result.passed());
        if (hasBelowPassingResult) {
            recommendations.add(
                    "Revise fundamentals and complete extra practice for assessments below passing marks.");
        }

        double overallPercentage = performance.overallPercentage().orElseThrow();
        if (overallPercentage < 40) {
            recommendations.add(
                    "Seek faculty support and follow a structured study plan.");
        }

        TrendDirection trend = calculatePerformanceTrend(performance).direction();
        if (trend == TrendDirection.DECLINING) {
            recommendations.add(
                    "Review topics from recent weak assessments and focus on targeted practice.");
        } else if (trend == TrendDirection.IMPROVING) {
            recommendations.add(
                    "Keep a consistent study routine and continue regular practice.");
        }

        if (overallPercentage >= 60) {
            recommendations.add(
                    "Try advanced exercises to deepen understanding and extend current strengths.");
        }

        if (recommendations.isEmpty()) {
            recommendations.add(
                    "Continue regular review and reassess progress after the next assessment.");
        }
        return List.copyOf(recommendations);
    }

    /**
     * Calculates average assessment percentages for every registered subject.
     *
     * @return subject results, including subjects with no assessments or recorded marks
     * @throws SQLException if a repository operation fails
     */
    public List<SubjectPerformance> analyzeSubjectPerformance() throws SQLException {
        Map<String, Subject> subjectsById = new LinkedHashMap<>();
        for (Subject subject : subjectRepository.getAllSubjects()) {
            subjectsById.put(subject.getSubjectId(), subject);
        }

        Map<String, Integer> assessmentCountsBySubjectId = new HashMap<>();
        for (Assessment assessment : assessmentRepository.getAllAssessments()) {
            Subject subject = assessment.getSubject();
            subjectsById.putIfAbsent(subject.getSubjectId(), subject);
            assessmentCountsBySubjectId.merge(subject.getSubjectId(), 1, Integer::sum);
        }

        Map<String, List<Double>> percentagesBySubject = new HashMap<>();
        for (Subject subject : subjectsById.values()) {
            percentagesBySubject.put(subject.getSubjectId(), new ArrayList<>());
        }

        for (Marks mark : marksRepository.getAllMarks()) {
            Subject subject = mark.getAssessment().getSubject();
            subjectsById.putIfAbsent(subject.getSubjectId(), subject);
            List<Double> percentages = percentagesBySubject.computeIfAbsent(
                    subject.getSubjectId(), ignored -> new ArrayList<>());
            percentages.add(mark.getMarksObtained() / mark.getAssessment().getMaxMarks() * 100);
        }

        List<SubjectPerformance> subjectResults = new ArrayList<>();
        for (Subject subject : subjectsById.values()) {
            List<Double> percentages = percentagesBySubject.get(subject.getSubjectId());
            if (percentages.isEmpty()) {
                subjectResults.add(new SubjectPerformance(
                        subject,
                        assessmentCountsBySubjectId.getOrDefault(subject.getSubjectId(), 0),
                        0,
                        OptionalDouble.empty(),
                        false));
                continue;
            }

            double totalPercentage = 0;
            for (double percentage : percentages) {
                totalPercentage += percentage;
            }
            double averagePercentage = totalPercentage / percentages.size();
            subjectResults.add(new SubjectPerformance(
                    subject,
                    assessmentCountsBySubjectId.getOrDefault(subject.getSubjectId(), 0),
                    percentages.size(),
                    OptionalDouble.of(averagePercentage),
                    averagePercentage < 50));
        }

        subjectResults.sort(Comparator.comparing(
                result -> result.subject().getSubjectName().toLowerCase(Locale.ROOT)));
        return List.copyOf(subjectResults);
    }

    private static PerformanceTrendReport calculatePerformanceTrend(
            StudentPerformanceAnalysis performance) {
        List<AssessmentPerformance> chronologicalResults =
                new ArrayList<>(performance.assessmentResults());
        chronologicalResults.sort(Comparator
                .comparing((AssessmentPerformance result) -> result.assessment().getAssessmentDate())
                .thenComparing(result -> result.assessment().getAssessmentId()));

        if (chronologicalResults.size() < 2) {
            return new PerformanceTrendReport(
                    performance,
                    chronologicalResults,
                    List.of(),
                    TrendDirection.INSUFFICIENT_DATA);
        }

        List<TrendComparison> comparisons = new ArrayList<>();
        boolean improving = false;
        boolean declining = false;
        for (int index = 1; index < chronologicalResults.size(); index++) {
            AssessmentPerformance previous = chronologicalResults.get(index - 1);
            AssessmentPerformance current = chronologicalResults.get(index);
            double percentagePointChange = current.percentage() - previous.percentage();
            TrendDirection direction;
            if (percentagePointChange > 0) {
                direction = TrendDirection.IMPROVING;
                improving = true;
            } else if (percentagePointChange < 0) {
                direction = TrendDirection.DECLINING;
                declining = true;
            } else {
                direction = TrendDirection.STABLE;
            }
            comparisons.add(new TrendComparison(previous, current, percentagePointChange, direction));
        }

        TrendDirection overallDirection;
        if (improving && declining) {
            overallDirection = TrendDirection.MIXED;
        } else if (improving) {
            overallDirection = TrendDirection.IMPROVING;
        } else if (declining) {
            overallDirection = TrendDirection.DECLINING;
        } else {
            overallDirection = TrendDirection.STABLE;
        }

        return new PerformanceTrendReport(
                performance, chronologicalResults, comparisons, overallDirection);
    }

    /** One assessment's marks and percentage for a student. */
    public record AssessmentPerformance(
            Assessment assessment,
            double marksObtained,
            double percentage,
            boolean passed) {
    }

    /** A student's total and assessment-level performance results. */
    public record StudentPerformanceAnalysis(
            Student student,
            List<AssessmentPerformance> assessmentResults,
            double totalMarksObtained,
            double totalMaximumMarks) {

        public StudentPerformanceAnalysis {
            assessmentResults = List.copyOf(assessmentResults);
        }

        public OptionalDouble overallPercentage() {
            if (totalMaximumMarks <= 0) {
                return OptionalDouble.empty();
            }
            return OptionalDouble.of(totalMarksObtained / totalMaximumMarks * 100);
        }
    }

    /** A student's risk level and the evidence supporting it. */
    public record AcademicRiskReport(
            StudentPerformanceAnalysis performance,
            RiskLevel riskLevel,
            boolean flaggedAtRisk,
            List<String> reasons) {

        public AcademicRiskReport {
            reasons = List.copyOf(reasons);
        }
    }

    /** The overall classification from the explicit academic-risk rules. */
    public enum RiskLevel {
        HIGH_RISK,
        MODERATE_RISK,
        LOW_RISK,
        INSUFFICIENT_DATA
    }

    /** One comparison between consecutive assessment percentages. */
    public record TrendComparison(
            AssessmentPerformance previous,
            AssessmentPerformance current,
            double percentagePointChange,
            TrendDirection direction) {
    }

    /** A student's chronological assessment results and their consecutive comparisons. */
    public record PerformanceTrendReport(
            StudentPerformanceAnalysis performance,
            List<AssessmentPerformance> chronologicalResults,
            List<TrendComparison> comparisons,
            TrendDirection direction) {

        public PerformanceTrendReport {
            chronologicalResults = List.copyOf(chronologicalResults);
            comparisons = List.copyOf(comparisons);
        }
    }

    /** The direction identified for a student's performance. */
    public enum TrendDirection {
        IMPROVING,
        DECLINING,
        STABLE,
        MIXED,
        INSUFFICIENT_DATA
    }

    /** A subject's assessment count, class average, and number of recorded results used. */
    public record SubjectPerformance(
            Subject subject,
            int assessmentCount,
            int recordedResults,
            OptionalDouble averagePercentage,
            boolean needsAttention) {
    }
}
