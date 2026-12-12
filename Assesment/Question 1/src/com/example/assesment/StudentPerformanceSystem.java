package com.hcl.assessment.question1;

import com.hcl.assessment.question1.model.Student;
import com.hcl.assessment.question1.service.StudentAnalyticsService;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Console entry point for the Student Performance Analytics system. */
public class StudentPerformanceSystem {
    public static void main(String[] args) {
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

        System.out.println("=== ALL STUDENT ACADEMIC RECORDS ===");
        analyticsService.getAllStudents().stream()
                .map(Student::formattedSummary)
                .forEach(System.out::println);

        Predicate<Student> distinctionPredicate = student -> student.percentage() > 75.0;
        System.out.println("\n=== STUDENTS SCORING ABOVE 75% (DISTINCTION) ===");
        analyticsService.filterStudents(distinctionPredicate).stream()
                .map(Student::formattedSummary)
                .forEach(System.out::println);

        double overallAverage = analyticsService.calculateOverallAveragePercentage();
        System.out.printf("\n=== OVERALL COLLEGE AVERAGE PERCENTAGE: %.2f%% ===\n", overallAverage);

        System.out.println("\n=== OVERALL COLLEGE TOPPER ===");
        analyticsService.findTopScorer()
                .ifPresentOrElse(
                        topper -> System.out.println(topper.formattedSummary()),
                        () -> System.out.println("No student records available.")
                );

        System.out.println("\n=== MERIT RANKING (SORTED BY TOTAL MARKS DESCENDING) ===");
        List<Student> rankedStudents = analyticsService.getStudentsSortedByTotalMarksDesc();
        for (int index = 0; index < rankedStudents.size(); index++) {
            System.out.printf("Rank %-2d -> %s%n", index + 1,
                    rankedStudents.get(index).formattedSummary());
        }

        System.out.println("\n=== STUDENTS GROUPED BY DEPARTMENT ===");
        analyticsService.groupByDepartment().forEach((department, students) -> {
            String names = students.stream()
                    .map(Student::name)
                    .collect(Collectors.joining(", "));
            System.out.printf("%-6s (%d): %s%n", department, students.size(), names);
        });

        System.out.println("\n=== OPTIONAL STUDENT LOOKUP ===");
        List.of("STU103", "STU999").forEach(searchId -> {
            String lookupResult = analyticsService.findStudentById(searchId)
                    .map(student -> "Found -> " + student.formattedSummary())
                    .orElse("Alert -> Student record with ID '" + searchId + "' is unavailable.");
            System.out.println(lookupResult);
        });

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            System.out.println("\n[Main Thread] Triggering asynchronous performance report generation...");
            CompletableFuture<String> reportFuture = analyticsService.generateDepartmentReportAsync(executor)
                    .exceptionally(error -> "Failed to generate report: " + error.getMessage());
            System.out.println(reportFuture.join());
        } finally {
            executor.shutdown();
        }
    }
}
