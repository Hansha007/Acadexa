package com.acadexa;

import com.acadexa.exception.AssessmentNotFoundException;
import com.acadexa.exception.DuplicateStudentException;
import com.acadexa.exception.StudentNotFoundException;
import com.acadexa.exception.SubjectNotFoundException;
import com.acadexa.model.Assessment;
import com.acadexa.model.Marks;
import com.acadexa.model.Student;
import com.acadexa.model.Subject;
import com.acadexa.repository.AssessmentRepository;
import com.acadexa.repository.MarksRepository;
import com.acadexa.repository.StudentRepository;
import com.acadexa.repository.SubjectRepository;
import com.acadexa.service.AssessmentService;
import com.acadexa.service.DashboardService;
import com.acadexa.service.MarksService;
import com.acadexa.service.SparkService;
import com.acadexa.service.StudentRankingService;
import com.acadexa.service.StudentService;
import com.acadexa.service.SubjectService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Runs Acadexa's interactive terminal application.
 */
public class App {

    private final Scanner scanner;
    private final StudentService studentService;
    private final StudentRankingService studentRankingService;
    private final SubjectService subjectService;
    private final AssessmentService assessmentService;
    private final MarksService marksService;
    private final SparkService sparkService;
    private final DashboardService dashboardService;

    private App(
            Scanner scanner,
            StudentService studentService,
            StudentRankingService studentRankingService,
            SubjectService subjectService,
            AssessmentService assessmentService,
            MarksService marksService,
            SparkService sparkService,
            DashboardService dashboardService) {
        this.scanner = scanner;
        this.studentService = studentService;
        this.studentRankingService = studentRankingService;
        this.subjectService = subjectService;
        this.assessmentService = assessmentService;
        this.marksService = marksService;
        this.sparkService = sparkService;
        this.dashboardService = dashboardService;
    }

    /**
     * Creates repository-backed services and starts the terminal application.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        StudentRepository studentRepository = new StudentRepository();
        SubjectRepository subjectRepository = new SubjectRepository();
        AssessmentRepository assessmentRepository = new AssessmentRepository();
        MarksRepository marksRepository = new MarksRepository();

        try (Scanner scanner = new Scanner(System.in)) {
            App app = new App(
                    scanner,
                    new StudentService(studentRepository),
                    new StudentRankingService(studentRepository, marksRepository),
                    new SubjectService(subjectRepository),
                    new AssessmentService(assessmentRepository, subjectRepository, marksRepository),
                    new MarksService(marksRepository, studentRepository, assessmentRepository),
                    new SparkService(
                            studentRepository, assessmentRepository, marksRepository, subjectRepository),
                    new DashboardService(
                            studentRepository, subjectRepository, assessmentRepository, marksRepository));
            app.run();
        }
    }

    private void run() {
        printBanner();
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readChoice("Choose an option: ", 1, 7);
            switch (choice) {
                case 1 -> studentMenu();
                case 2 -> subjectMenu();
                case 3 -> assessmentMenu();
                case 4 -> marksMenu();
                case 5 -> sparkMenu();
                case 6 -> showDashboard();
                case 7, -1 -> running = false;
                default -> throw new IllegalStateException("Unexpected menu choice.");
            }
        }

        System.out.println();
        System.out.println("Thank you for using Acadexa. Goodbye!");
    }

    private void printBanner() {
        System.out.println("==============================================================");
        System.out.println("                           ACADEXA");
        System.out.println("       Student Performance & Academic Intelligence System");
        System.out.println("                  \"From Marks to Meaning.\"");
        System.out.println("==============================================================");
    }

    private void printMainMenu() {
        printSection("Main Menu");
        System.out.println("1. Student Management");
        System.out.println("2. Subject Management");
        System.out.println("3. Assessment Management");
        System.out.println("4. Marks Management");
        System.out.println("5. SPARK - Academic Intelligence");
        System.out.println("6. Dashboard");
        System.out.println("7. Exit");
    }

    private void studentMenu() {
        while (true) {
            printSection("Student Management");
            System.out.println("1. Add student");
            System.out.println("2. View all students");
            System.out.println("3. Search student by ID");
            System.out.println("4. Search students by name");
            System.out.println("5. Update student");
            System.out.println("6. Delete student");
            System.out.println("7. View academic ranking");
            System.out.println("8. Back to main menu");

            int choice = readChoice("Choose an option: ", 1, 8);
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> searchStudentById();
                case 4 -> searchStudentsByName();
                case 5 -> updateStudent();
                case 6 -> deleteStudent();
                case 7 -> viewStudentRankings();
                case 8, -1 -> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected student menu choice.");
            }
        }
    }

    private void addStudent() {
        printSection("Add Student");
        String studentId = readText("Student ID: ");
        String name = readText("Name: ");
        String email = readText("Email: ");
        String department = readText("Department: ");
        int semester = readInteger("Semester: ");

        perform(() -> {
            studentService.addStudent(studentId, name, email, department, semester);
            showSuccess("Student added.");
        });
    }

    private void viewStudents() {
        perform(() -> displayStudents(studentService.getAllStudents()));
    }

    private void viewStudentRankings() {
        perform(() -> displayStudentRankings(studentRankingService.getStudentRankings()));
    }

    private void searchStudentById() {
        String studentId = readText("Student ID: ");
        perform(() -> displayStudents(List.of(studentService.findStudentById(studentId))));
    }

    private void searchStudentsByName() {
        String name = readText("Name contains: ");
        perform(() -> displayStudents(studentService.searchStudentsByName(name)));
    }

    private void updateStudent() {
        printSection("Update Student");
        String studentId = readText("Student ID: ");
        String name = readText("New name: ");
        String email = readText("New email: ");
        String department = readText("New department: ");
        int semester = readInteger("New semester: ");

        perform(() -> {
            studentService.updateStudent(studentId, name, email, department, semester);
            showSuccess("Student updated.");
        });
    }

    private void deleteStudent() {
        String studentId = readText("Student ID to delete: ");
        if (!confirmDeletion("student", studentId)) {
            showCancelled();
            return;
        }

        perform(() -> {
            studentService.deleteStudent(studentId);
            showSuccess("Student deleted.");
        });
    }

    private void subjectMenu() {
        while (true) {
            printSection("Subject Management");
            System.out.println("1. Add subject");
            System.out.println("2. View all subjects");
            System.out.println("3. Search subject by ID");
            System.out.println("4. Update subject");
            System.out.println("5. Delete subject");
            System.out.println("6. Back to main menu");

            int choice = readChoice("Choose an option: ", 1, 6);
            switch (choice) {
                case 1 -> addSubject();
                case 2 -> viewSubjects();
                case 3 -> searchSubjectById();
                case 4 -> updateSubject();
                case 5 -> deleteSubject();
                case 6, -1 -> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected subject menu choice.");
            }
        }
    }

    private void addSubject() {
        printSection("Add Subject");
        String subjectId = readText("Subject ID: ");
        String subjectCode = readText("Subject code: ");
        String subjectName = readText("Subject name: ");
        int credits = readInteger("Credits: ");

        perform(() -> {
            Subject subject = new Subject(subjectId, subjectCode, subjectName, credits);
            subjectService.addSubject(subject);
            showSuccess("Subject added.");
        });
    }

    private void viewSubjects() {
        perform(() -> displaySubjects(subjectService.getAllSubjects()));
    }

    private void searchSubjectById() {
        String subjectId = readText("Subject ID: ");
        perform(() -> displaySubjects(List.of(subjectService.findSubjectById(subjectId))));
    }

    private void updateSubject() {
        printSection("Update Subject");
        String subjectId = readText("Subject ID: ");
        String subjectCode = readText("New subject code: ");
        String subjectName = readText("New subject name: ");
        int credits = readInteger("New credits: ");

        perform(() -> {
            Subject subject = new Subject(subjectId, subjectCode, subjectName, credits);
            subjectService.updateSubject(subject);
            showSuccess("Subject updated.");
        });
    }

    private void deleteSubject() {
        String subjectId = readText("Subject ID to delete: ");
        if (!confirmDeletion("subject", subjectId)) {
            showCancelled();
            return;
        }

        perform(() -> {
            subjectService.deleteSubject(subjectId);
            showSuccess("Subject deleted.");
        });
    }

    private void assessmentMenu() {
        while (true) {
            printSection("Assessment Management");
            System.out.println("1. Create assessment");
            System.out.println("2. View assessments");
            System.out.println("3. Search assessment by ID");
            System.out.println("4. Update assessment");
            System.out.println("5. Delete assessment");
            System.out.println("6. Back to main menu");

            int choice = readChoice("Choose an option: ", 1, 6);
            switch (choice) {
                case 1 -> addAssessment();
                case 2 -> viewAssessments();
                case 3 -> searchAssessmentById();
                case 4 -> updateAssessment();
                case 5 -> deleteAssessment();
                case 6, -1 -> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected assessment menu choice.");
            }
        }
    }

    private void addAssessment() {
        printSection("Create Assessment");
        String assessmentId = readText("Assessment ID: ");
        String assessmentName = readText("Assessment name: ");
        String subjectId = readText("Subject ID: ");
        double maxMarks = readDouble("Maximum marks: ");
        double passingMarks = readDouble("Passing marks: ");
        LocalDate assessmentDate = readDate("Assessment date (YYYY-MM-DD): ");

        perform(() -> {
            Subject subject = subjectService.findSubjectById(subjectId);
            Assessment assessment = new Assessment(
                    assessmentId, assessmentName, subject, maxMarks, passingMarks, assessmentDate);
            assessmentService.addAssessment(assessment);
            showSuccess("Assessment created.");
        });
    }

    private void viewAssessments() {
        perform(() -> displayAssessments(assessmentService.getAllAssessments()));
    }

    private void searchAssessmentById() {
        String assessmentId = readText("Assessment ID: ");
        perform(() -> displayAssessments(List.of(assessmentService.findAssessmentById(assessmentId))));
    }

    private void updateAssessment() {
        printSection("Update Assessment");
        String assessmentId = readText("Assessment ID: ");
        String assessmentName = readText("New assessment name: ");
        String subjectId = readText("New subject ID: ");
        double maxMarks = readDouble("New maximum marks: ");
        double passingMarks = readDouble("New passing marks: ");
        LocalDate assessmentDate = readDate("New assessment date (YYYY-MM-DD): ");

        perform(() -> {
            Subject subject = subjectService.findSubjectById(subjectId);
            Assessment assessment = new Assessment(
                    assessmentId, assessmentName, subject, maxMarks, passingMarks, assessmentDate);
            assessmentService.updateAssessment(assessment);
            showSuccess("Assessment updated.");
        });
    }

    private void deleteAssessment() {
        String assessmentId = readText("Assessment ID to delete: ");
        if (!confirmDeletion("assessment", assessmentId)) {
            showCancelled();
            return;
        }

        perform(() -> {
            assessmentService.deleteAssessment(assessmentId);
            showSuccess("Assessment deleted.");
        });
    }

    private void marksMenu() {
        while (true) {
            printSection("Marks Management");
            System.out.println("1. Enter marks");
            System.out.println("2. View all marks");
            System.out.println("3. View marks by student ID");
            System.out.println("4. Update marks");
            System.out.println("5. Delete marks");
            System.out.println("6. Back to main menu");

            int choice = readChoice("Choose an option: ", 1, 6);
            switch (choice) {
                case 1 -> addMarks();
                case 2 -> viewAllMarks();
                case 3 -> viewMarksByStudentId();
                case 4 -> updateMarks();
                case 5 -> deleteMarks();
                case 6, -1 -> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected marks menu choice.");
            }
        }
    }

    private void addMarks() {
        printSection("Enter Marks");
        String marksId = readText("Marks record ID: ");
        String studentId = readText("Student ID: ");
        String assessmentId = readText("Assessment ID: ");
        double marksObtained = readDouble("Marks obtained: ");

        perform(() -> {
            Student student = studentService.findStudentById(studentId);
            Assessment assessment = assessmentService.findAssessmentById(assessmentId);
            Marks marks = new Marks(marksId, student, assessment, marksObtained);
            marksService.addMarks(marks);
            showSuccess("Marks entered.");
        });
    }

    private void viewAllMarks() {
        perform(() -> displayMarks(marksService.getAllMarks()));
    }

    private void viewMarksByStudentId() {
        String studentId = readText("Student ID: ");
        perform(() -> displayMarks(marksService.getMarksByStudentId(studentId)));
    }

    private void updateMarks() {
        printSection("Update Marks");
        String marksId = readText("Marks record ID: ");
        String studentId = readText("Student ID: ");
        String assessmentId = readText("Assessment ID: ");
        double marksObtained = readDouble("New marks obtained: ");

        perform(() -> {
            Student student = studentService.findStudentById(studentId);
            Assessment assessment = assessmentService.findAssessmentById(assessmentId);
            Marks marks = new Marks(marksId, student, assessment, marksObtained);
            marksService.updateMarks(marks);
            showSuccess("Marks updated.");
        });
    }

    private void deleteMarks() {
        String marksId = readText("Marks record ID to delete: ");
        if (!confirmDeletion("marks record", marksId)) {
            showCancelled();
            return;
        }

        perform(() -> {
            marksService.deleteMarks(marksId);
            showSuccess("Marks record deleted.");
        });
    }

    private void sparkMenu() {
        while (true) {
            printSection("SPARK - Academic Intelligence");
            System.out.println("Student Performance Analysis & Recommendation Kernel");
            System.out.println("1. Analyze individual student");
            System.out.println("2. Detect academic risk");
            System.out.println("3. View performance trend");
            System.out.println("4. View improvement recommendations");
            System.out.println("5. Class and subject performance analysis");
            System.out.println("6. Back to main menu");

            int choice = readChoice("Choose an option: ", 1, 6);
            switch (choice) {
                case 1 -> analyzeIndividualStudent();
                case 2 -> detectAcademicRisk();
                case 3 -> viewPerformanceTrend();
                case 4 -> viewImprovementRecommendations();
                case 5 -> viewSubjectPerformance();
                case 6, -1 -> {
                    return;
                }
                default -> throw new IllegalStateException("Unexpected SPARK menu choice.");
            }
        }
    }

    private void analyzeIndividualStudent() {
        String studentId = readText("Student ID: ");
        perform(() -> displayStudentPerformance(
                sparkService.analyzeStudentPerformance(studentId)));
    }

    private void detectAcademicRisk() {
        String studentId = readText("Student ID: ");
        perform(() -> displayRiskReport(sparkService.detectAcademicRisk(studentId)));
    }

    private void viewPerformanceTrend() {
        String studentId = readText("Student ID: ");
        perform(() -> displayTrendReport(sparkService.analyzePerformanceTrend(studentId)));
    }

    private void viewImprovementRecommendations() {
        String studentId = readText("Student ID: ");
        perform(() -> {
            List<String> recommendations =
                    sparkService.getPersonalizedRecommendations(studentId);
            printSection("Personalized Recommendations");
            for (String recommendation : recommendations) {
                System.out.println("- " + recommendation);
            }
        });
    }

    private void viewSubjectPerformance() {
        perform(() -> displaySubjectPerformance(sparkService.analyzeSubjectPerformance()));
    }

    private static void displayStudentPerformance(
            SparkService.StudentPerformanceAnalysis performance) {
        printSection("Student Performance Analysis");
        System.out.println("Student: " + performance.student().getName()
                + " (" + performance.student().getStudentId() + ")");
        System.out.println("Total marks obtained: " + formatNumber(performance.totalMarksObtained()));
        System.out.println("Total maximum marks:  " + formatNumber(performance.totalMaximumMarks()));

        if (performance.overallPercentage().isPresent()) {
            System.out.printf(
                    Locale.ROOT,
                    "Overall percentage:   %.2f%%%n",
                    performance.overallPercentage().getAsDouble());
        } else {
            System.out.println("Overall percentage:   N/A (no marks recorded)");
        }

        List<String[]> rows = new ArrayList<>();
        for (SparkService.AssessmentPerformance result : performance.assessmentResults()) {
            Assessment assessment = result.assessment();
            rows.add(new String[] {
                    assessment.getAssessmentName(),
                    assessment.getSubject().getSubjectName(),
                    assessment.getAssessmentDate().toString(),
                    formatNumber(result.marksObtained()),
                    formatNumber(assessment.getMaxMarks()),
                    String.format(Locale.ROOT, "%.2f%%", result.percentage()),
                    result.passed() ? "Pass" : "Below pass"
            });
        }
        printTable(
                new String[] {"Assessment", "Subject", "Date", "Obtained", "Maximum", "Percent", "Status"},
                new int[] {22, 22, 12, 12, 12, 12, 14},
                rows);
        if (performance.assessmentResults().isEmpty()) {
            System.out.println("No marks are recorded for this student yet.");
        }
    }

    private static void displayRiskReport(SparkService.AcademicRiskReport report) {
        printSection("Academic Risk Detection");
        System.out.println("Student: " + report.performance().student().getName()
                + " (" + report.performance().student().getStudentId() + ")");
        System.out.println("Classification: " + report.riskLevel().name().replace('_', ' '));
        System.out.println("Flagged as academically at risk: " + (report.flaggedAtRisk() ? "Yes" : "No"));
        System.out.println("Reasons:");
        for (String reason : report.reasons()) {
            System.out.println("- " + reason);
        }
    }

    private static void displayTrendReport(SparkService.PerformanceTrendReport report) {
        printSection("Performance Trend");
        System.out.println("Student: " + report.performance().student().getName()
                + " (" + report.performance().student().getStudentId() + ")");

        if (report.direction() == SparkService.TrendDirection.INSUFFICIENT_DATA) {
            System.out.println("A trend requires at least two recorded assessment results.");
            return;
        }

        System.out.println("Overall trend: " + report.direction());
        List<String[]> rows = new ArrayList<>();
        for (SparkService.TrendComparison comparison : report.comparisons()) {
            rows.add(new String[] {
                    comparison.previous().assessment().getAssessmentName(),
                    comparison.previous().assessment().getAssessmentDate().toString(),
                    comparison.current().assessment().getAssessmentName(),
                    comparison.current().assessment().getAssessmentDate().toString(),
                    String.format(Locale.ROOT, "%+.2f points", comparison.percentagePointChange()),
                    comparison.direction().toString()
            });
        }
        printTable(
                new String[] {
                        "Previous assessment", "Date", "Current assessment", "Date", "Change", "Direction"
                },
                new int[] {24, 12, 24, 12, 18, 16},
                rows);
    }

    private static void displaySubjectPerformance(
            List<SparkService.SubjectPerformance> subjectResults) {
        printSection("Class and Subject Performance");
        List<String[]> rows = new ArrayList<>();
        for (SparkService.SubjectPerformance result : subjectResults) {
            String average = result.averagePercentage().isPresent()
                    ? String.format(Locale.ROOT, "%.2f%%", result.averagePercentage().getAsDouble())
                    : "N/A";
            String status;
            if (result.assessmentCount() == 0) {
                status = "No assessment data available";
            } else if (result.recordedResults() == 0) {
                status = "No marks recorded";
            } else {
                status = result.needsAttention() ? "Needs attention" : "On track";
            }
            rows.add(new String[] {
                    result.subject().getSubjectName(),
                    result.subject().getSubjectCode(),
                    Integer.toString(result.assessmentCount()),
                    Integer.toString(result.recordedResults()),
                    average,
                    status
            });
        }
        printTable(
                new String[] {"Subject", "Code", "Assessments", "Recorded results", "Average", "Status"},
                new int[] {24, 12, 12, 18, 12, 32},
                rows);
        if (subjectResults.isEmpty()) {
            System.out.println("No subjects are registered for analysis.");
        }
    }

    private void showDashboard() {
        perform(() -> displayDashboard(dashboardService.getDashboardStatistics()));
    }

    private static void displayDashboard(DashboardService.DashboardStatistics statistics) {
        printSection("Acadexa Dashboard");
        System.out.printf("%-48s %d%n", "Total registered students:", statistics.totalStudents());
        System.out.printf("%-48s %d%n", "Total subjects:", statistics.totalSubjects());
        System.out.printf("%-48s %d%n", "Total assessments:", statistics.totalAssessments());
        System.out.printf("%-48s %d%n", "Total marks records:", statistics.totalMarksRecords());
        System.out.printf("%-48s %d%n", "Students with recorded marks:", statistics.studentsWithMarks());

        if (statistics.overallClassAveragePercentage().isPresent()) {
            System.out.printf(
                    Locale.ROOT,
                    "%-48s %.2f%%%n",
                    "Overall class average percentage:",
                    statistics.overallClassAveragePercentage().getAsDouble());
        } else {
            System.out.printf("%-48s %s%n", "Overall class average percentage:", "N/A (no marks records)");
        }

        System.out.printf("%-48s %d%n", "Students below 40%:", statistics.studentsBelow40Percent());
        System.out.printf(
                "%-48s %d%n",
                "Students from 40% to below 60%:",
                statistics.studentsBetween40AndBelow60Percent());
        System.out.printf("%-48s %d%n", "Students at 60% or above:", statistics.studentsAtLeast60Percent());
    }

    private static void displayStudents(List<Student> students) {
        List<String[]> rows = new ArrayList<>();
        for (Student student : students) {
            rows.add(new String[] {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail(),
                    student.getDepartment(),
                    Integer.toString(student.getSemester())
            });
        }
        printTable(
                new String[] {"Student ID", "Name", "Email", "Department", "Semester"},
                new int[] {12, 24, 30, 20, 10},
                rows);
    }

    private static void displayStudentRankings(
            List<StudentRankingService.StudentRanking> rankings) {
        printSection("Student Academic Ranking");
        if (rankings.isEmpty()) {
            System.out.println("No students can be ranked because no marks have been recorded.");
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (StudentRankingService.StudentRanking ranking : rankings) {
            rows.add(new String[] {
                    Integer.toString(ranking.rank()),
                    ranking.student().getStudentId(),
                    ranking.student().getName(),
                    formatNumber(ranking.totalMarksObtained()),
                    formatNumber(ranking.totalMaximumMarks()),
                    String.format(Locale.ROOT, "%.2f%%", ranking.percentage())
            });
        }
        printTable(
                new String[] {"Rank", "Student ID", "Name", "Marks", "Maximum", "Percentage"},
                new int[] {8, 14, 24, 12, 12, 12},
                rows);
    }

    private static void displaySubjects(List<Subject> subjects) {
        List<String[]> rows = new ArrayList<>();
        for (Subject subject : subjects) {
            rows.add(new String[] {
                    subject.getSubjectId(),
                    subject.getSubjectCode(),
                    subject.getSubjectName(),
                    Integer.toString(subject.getCredits())
            });
        }
        printTable(
                new String[] {"Subject ID", "Code", "Subject name", "Credits"},
                new int[] {14, 14, 32, 10},
                rows);
    }

    private static void displayAssessments(List<Assessment> assessments) {
        List<String[]> rows = new ArrayList<>();
        for (Assessment assessment : assessments) {
            rows.add(new String[] {
                    assessment.getAssessmentId(),
                    assessment.getAssessmentName(),
                    assessment.getSubject().getSubjectCode(),
                    formatNumber(assessment.getMaxMarks()),
                    formatNumber(assessment.getPassingMarks()),
                    assessment.getAssessmentDate().toString()
            });
        }
        printTable(
                new String[] {"Assessment ID", "Name", "Subject", "Max", "Pass", "Date"},
                new int[] {16, 24, 14, 10, 10, 12},
                rows);
    }

    private static void displayMarks(List<Marks> marks) {
        List<String[]> rows = new ArrayList<>();
        for (Marks mark : marks) {
            double percentage = mark.getMarksObtained()
                    / mark.getAssessment().getMaxMarks() * 100;
            rows.add(new String[] {
                    mark.getMarksId(),
                    mark.getStudent().getStudentId(),
                    mark.getStudent().getName(),
                    mark.getAssessment().getAssessmentName(),
                    formatNumber(mark.getMarksObtained()),
                    String.format(Locale.ROOT, "%.2f%%", percentage)
            });
        }
        printTable(
                new String[] {"Marks ID", "Student ID", "Student", "Assessment", "Score", "Percent"},
                new int[] {14, 14, 22, 24, 10, 10},
                rows);
    }

    private static void printTable(String[] headers, int[] widths, List<String[]> rows) {
        StringBuilder border = new StringBuilder("+");
        for (int width : widths) {
            border.append("-".repeat(width + 2)).append("+");
        }

        System.out.println(border);
        printTableRow(headers, widths);
        System.out.println(border);
        for (String[] row : rows) {
            printTableRow(row, widths);
        }
        System.out.println(border);
        if (rows.isEmpty()) {
            System.out.println("No records found.");
        }
    }

    private static void printTableRow(String[] cells, int[] widths) {
        for (int index = 0; index < widths.length; index++) {
            String value = index < cells.length ? cells[index] : "";
            System.out.printf(" %-" + widths[index] + "s |", truncate(value, widths[index]));
        }
        System.out.println();
    }

    private static String truncate(String value, int width) {
        if (value.length() <= width) {
            return value;
        }
        if (width == 1) {
            return value.substring(0, 1);
        }
        return value.substring(0, width - 1) + "~";
    }

    private static String formatNumber(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private int readChoice(String prompt, int minimum, int maximum) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return -1;
            }

            try {
                int choice = Integer.parseInt(input);
                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }
            } catch (NumberFormatException exception) {
                // Invalid input is handled with the same prompt as out-of-range choices.
            }
            System.out.printf("Enter a number from %d to %d.%n", minimum, maximum);
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return -1;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return Double.NaN;
            }

            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // Show one clear validation message below.
            }
            System.out.println("Enter a finite number.");
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return null;
            }

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException exception) {
                System.out.println("Enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private String readText(String prompt) {
        String input = readLine(prompt);
        return input == null ? "" : input;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private boolean confirmDeletion(String recordType, String recordId) {
        String confirmation = readText(
                "Delete " + recordType + " '" + recordId + "'? Enter y to confirm: ");
        return confirmation.equalsIgnoreCase("y");
    }

    private void perform(SqlOperation operation) {
        try {
            operation.run();
        } catch (SQLException exception) {
            String message = exception.getMessage();
            System.out.println("Database error: "
                    + (message == null || message.isBlank()
                            ? "The operation could not be completed."
                            : message));
        } catch (IllegalArgumentException
                | StudentNotFoundException
                | SubjectNotFoundException
                | AssessmentNotFoundException
                | DuplicateStudentException exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private static void printSection(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void showSuccess(String message) {
        System.out.println("Success: " + message);
    }

    private static void showCancelled() {
        System.out.println("Deletion cancelled.");
    }

    @FunctionalInterface
    private interface SqlOperation {
        void run() throws SQLException;
    }
}
