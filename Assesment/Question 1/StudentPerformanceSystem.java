package com.college.analytics;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Student Performance Analytics and Management System (Java 8–21)
 */
public class StudentPerformanceSystem {

    /**
     * Immutable Student record (Java 16+) holding student metadata and 3 subject marks.
     */
    public record Student(
            String studentId,
            String name,
            String department,
            int semester,
            double subject1Marks,
            double subject2Marks,
            double subject3Marks
    ) {
        // Compact constructor for defensive validation
        public Student {
            if (studentId == null || studentId.isBlank()) {
                throw new IllegalArgumentException("Student ID cannot be blank");
            }
            if (subject1Marks < 0 || subject1Marks > 100
                    || subject2Marks < 0 || subject2Marks > 100
                    || subject3Marks < 0 || subject3Marks > 100) {
                throw new IllegalArgumentException("Subject marks must be between 0 and 100");
            }
        }

        public double totalMarks() {
            return subject1Marks + subject2Marks + subject3Marks;
        }

        public double percentage() {
            return (totalMarks() / 300.0) * 100.0;
        }

        public String formattedSummary() {
            return String.format("%-8s | %-18s | %-6s | Sem %-2d | Marks: [%5.1f, %5.1f, %5.1f] | Total: %6.1f | %6.2f%%",
                    studentId, name, department, semester,
                    subject1Marks, subject2Marks, subject3Marks,
                    totalMarks(), percentage());
        }
    }

    /**
     * Service layer encapsulating Stream analytics, Optional lookups, and async reporting.
     */
    public static class StudentAnalyticsService {

        private final List<Student> students;

        // Stores an unmodifiable copy of the student records
        public StudentAnalyticsService(List<Student> students) {
            this.students = List.copyOf(students);
        }

        public List<Student> getAllStudents() {
            return students;
        }

        // 1. Filter students using Predicate and Streams
        public List<Student> filterStudents(Predicate<Student> condition) {
            return students.stream()
                    .filter(condition)
                    .toList(); // Returns an unmodifiable List (Java 16+)
        }

        // 2. Calculate overall average percentage using mapToDouble() and average()
        public double calculateOverallAveragePercentage() {
            return students.stream()
                    .mapToDouble(Student::percentage)
                    .average()
                    .orElse(0.0);
        }

        // 3. Identify the student with the highest total marks
        public Optional<Student> findTopScorer() {
            return students.stream()
                    .max(Comparator.comparingDouble(Student::totalMarks));
        }

        // 4. Group students by department using Collectors.groupingBy()
        public Map<String, List<Student>> groupByDepartment() {
            return students.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.groupingBy(Student::department),
                            Map::copyOf // Immutable map wrapper
                    ));
        }

        // 5. Sort students by total marks descending using Comparator
        public List<Student> getStudentsSortedByTotalMarksDesc() {
            return students.stream()
                    .sorted(Comparator.comparingDouble(Student::totalMarks)
                            .reversed()
                            .thenComparing(Student::name))
                    .toList();
        }

        // 6. Optional-based safe lookup by Student ID
        public Optional<Student> findStudentById(String studentId) {
            return students.stream()
                    .filter(s -> s.studentId().equalsIgnoreCase(studentId))
                    .findFirst();
        }

        // 7. Asynchronous department-wise performance report using CompletableFuture
        public CompletableFuture<String> generateDepartmentReportAsync(ExecutorService executor) {
            return CompletableFuture.supplyAsync(() -> {
                StringBuilder report = new StringBuilder();
                report.append("\n=========================================================================================\n");
                report.append("                     DEPARTMENT-WISE STUDENT PERFORMANCE REPORT\n");
                report.append("=========================================================================================\n");

                Map<String, List<Student>> grouped = groupByDepartment();

                grouped.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> {
                            String dept = entry.getKey();
                            List<Student> deptStudents = entry.getValue();

                            DoubleSummaryStatistics stats = deptStudents.stream()
                                    .mapToDouble(Student::percentage)
                                    .summaryStatistics();

                            Optional<Student> deptTopper = deptStudents.stream()
                                    .max(Comparator.comparingDouble(Student::totalMarks));

                            long distinctionCount = deptStudents.stream()
                                    .filter(s -> s.percentage() > 75.0)
                                    .count();

                            report.append(String.format("\nDepartment: %s (Total Students: %d)\n", dept, stats.getCount()));
                            report.append(String.format("  - Average Percentage : %.2f%%\n", stats.getAverage()));
                            report.append(String.format("  - Highest Percentage : %.2f%%\n", stats.getMax()));
                            report.append(String.format("  - Lowest Percentage  : %.2f%%\n", stats.getMin()));
                            report.append(String.format("  - Distinction (>75%%) : %d student(s)\n", distinctionCount));
                            deptTopper.ifPresent(topper -> report.append(
                                    String.format("  - Department Topper  : %s (%s) - %.1f/300 (%.2f%%)\n",
                                            topper.name(), topper.studentId(), topper.totalMarks(), topper.percentage())
                            ));
                        });

                report.append("\n=========================================================================================\n");
                return report.toString();
            }, executor);
        }
    }

    public static void main(String[] args) {
        // Immutable collection of 12 student records using List.of()
        List<Student> initialRecords = List.of(
                new Student("STU101", "Aarav Sharma", "CSE", 5, 88.0, 92.0, 85.0),
                new Student("STU102", "Priya Nair", "ECE", 5, 79.0, 81.0, 76.0),
                new Student("STU103", "Karthik Raja", "CSE", 5, 95.0, 91.0, 94.0),
                new Student("STU104", "Divya Menon", "IT", 3, 68.0, 72.0, 70.0),
                new Student("STU105", "Rohan Verma", "MECH", 7, 62.0, 58.0, 65.0),
                new Student("STU106", "Sneha Iyer", "ECE", 5, 90.0, 87.0, 92.0),
                new Student("STU107", "Vikramaditya S", "IT", 3, 84.0, 79.0, 88.0),
                new Student("STU108", "Ananya Krishnan", "CSE", 5, 74.0, 75.0, 73.0),
                new Student("STU109", "Manoj Kumar", "MECH", 7, 78.0, 80.0, 77.0),
                new Student("STU110", "Meera Sundaram", "IT", 3, 91.0, 94.0, 89.0),
                new Student("STU111", "Harishankar V", "ECE", 5, 64.0, 69.0, 61.0),
                new Student("STU112", "Kavya Balaji", "CSE", 5, 82.0, 86.0, 80.0)
        );

        StudentAnalyticsService analyticsService = new StudentAnalyticsService(initialRecords);

        // 1. Display all student details using method reference
        System.out.println("=== ALL STUDENT ACADEMIC RECORDS ===");
        analyticsService.getAllStudents().stream()
                .map(Student::formattedSummary)
                .forEach(System.out::println);

        // 2. Filter students who scored > 75% using Predicate
        Predicate<Student> distinctionPredicate = student -> student.percentage() > 75.0;
        System.out.println("\n=== STUDENTS SCORING ABOVE 75% (DISTINCTION) ===");
        analyticsService.filterStudents(distinctionPredicate).stream()
                .map(Student::formattedSummary)
                .forEach(System.out::println);

        // 3. Calculate average percentage using mapToDouble() and average()
        double overallAvg = analyticsService.calculateOverallAveragePercentage();
        System.out.printf("\n=== OVERALL COLLEGE AVERAGE PERCENTAGE: %.2f%% ===\n", overallAvg);

        // 4. Identify the overall top scorer
        System.out.println("\n=== OVERALL COLLEGE TOPPER ===");
        analyticsService.findTopScorer()
                .ifPresentOrElse(
                        topper -> System.out.println(topper.formattedSummary()),
                        () -> System.out.println("No student records available.")
                );

        // 5. Sort students by total marks (Descending) using Comparator
        System.out.println("\n=== MERIT RANKING (SORTED BY TOTAL MARKS DESCENDING) ===");
        List<Student> rankedStudents = analyticsService.getStudentsSortedByTotalMarksDesc();
        for (int i = 0; i < rankedStudents.size(); i++) {
            System.out.printf("Rank %-2d -> %s%n", i + 1, rankedStudents.get(i).formattedSummary());
        }

        // 6. Group students by department using Collectors.groupingBy()
        System.out.println("\n=== STUDENTS GROUPED BY DEPARTMENT ===");
        analyticsService.groupByDepartment().forEach((dept, list) -> {
            String names = list.stream()
                    .map(Student::name)
                    .collect(Collectors.joining(", "));
            System.out.printf("%-6s (%d): %s%n", dept, list.size(), names);
        });

        // 7. Demonstrate Optional handling for existing and missing student IDs
        System.out.println("\n=== OPTIONAL STUDENT LOOKUP ===");
        List.of("STU103", "STU999").forEach(searchId -> {
            String lookupResult = analyticsService.findStudentById(searchId)
                    .map(s -> "Found -> " + s.formattedSummary())
                    .orElse("Alert -> Student record with ID '" + searchId + "' is unavailable.");
            System.out.println(lookupResult);
        });

        // 8. Execute asynchronous report generation with CompletableFuture
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            System.out.println("\n[Main Thread] Triggering asynchronous performance report generation...");
            CompletableFuture<String> reportFuture = analyticsService.generateDepartmentReportAsync(executor)
                    .exceptionally(ex -> "Failed to generate report: " + ex.getMessage());

            // Block and retrieve result once async task completes
            String finalReport = reportFuture.join();
            System.out.println(finalReport);
        } finally {
            executor.shutdown();
        }
    }
}