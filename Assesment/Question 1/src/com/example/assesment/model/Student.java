package com.hcl.assessment.question1.model;

/** Immutable student academic record. */
public record Student(
        String studentId,
        String name,
        String department,
        int semester,
        double subject1Marks,
        double subject2Marks,
        double subject3Marks
) {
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
