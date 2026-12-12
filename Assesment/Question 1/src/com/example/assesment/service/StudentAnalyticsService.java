package com.hcl.assessment.question1.service;

import com.hcl.assessment.question1.model.Student;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Provides student filtering, ranking, grouping, lookup and reporting operations. */
public class StudentAnalyticsService {
    private final List<Student> students;

    public StudentAnalyticsService(List<Student> students) {
        this.students = List.copyOf(students);
    }

    public List<Student> getAllStudents() {
        return students;
    }

    public List<Student> filterStudents(Predicate<Student> condition) {
        return students.stream().filter(condition).toList();
    }

    public double calculateOverallAveragePercentage() {
        return students.stream()
                .mapToDouble(Student::percentage)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> findTopScorer() {
        return students.stream()
                .max(Comparator.comparingDouble(Student::totalMarks));
    }

    public Map<String, List<Student>> groupByDepartment() {
        return students.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(Student::department),
                        Map::copyOf
                ));
    }

    public List<Student> getStudentsSortedByTotalMarksDesc() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::totalMarks)
                        .reversed()
                        .thenComparing(Student::name))
                .toList();
    }

    public Optional<Student> findStudentById(String studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return students.stream()
                .filter(student -> student.studentId().equalsIgnoreCase(studentId))
                .findFirst();
    }

    public CompletableFuture<String> generateDepartmentReportAsync(ExecutorService executor) {
        return CompletableFuture.supplyAsync(() -> {
            StringBuilder report = new StringBuilder();
            report.append("\n=========================================================================================\n");
            report.append("                     DEPARTMENT-WISE STUDENT PERFORMANCE REPORT\n");
            report.append("=========================================================================================\n");

            groupByDepartment().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> appendDepartmentReport(report, entry.getKey(), entry.getValue()));

            report.append("\n=========================================================================================\n");
            return report.toString();
        }, executor);
    }

    private void appendDepartmentReport(StringBuilder report, String department, List<Student> departmentStudents) {
        DoubleSummaryStatistics stats = departmentStudents.stream()
                .mapToDouble(Student::percentage)
                .summaryStatistics();

        Optional<Student> departmentTopper = departmentStudents.stream()
                .max(Comparator.comparingDouble(Student::totalMarks));

        long distinctionCount = departmentStudents.stream()
                .filter(student -> student.percentage() > 75.0)
                .count();

        report.append(String.format("\nDepartment: %s (Total Students: %d)\n",
                department, stats.getCount()));
        report.append(String.format("  - Average Percentage : %.2f%%\n", stats.getAverage()));
        report.append(String.format("  - Highest Percentage : %.2f%%\n", stats.getMax()));
        report.append(String.format("  - Lowest Percentage  : %.2f%%\n", stats.getMin()));
        report.append(String.format("  - Distinction (>75%%) : %d student(s)\n", distinctionCount));
        departmentTopper.ifPresent(topper -> report.append(
                String.format("  - Department Topper  : %s (%s) - %.1f/300 (%.2f%%)\n",
                        topper.name(), topper.studentId(), topper.totalMarks(), topper.percentage())
        ));
    }
}
