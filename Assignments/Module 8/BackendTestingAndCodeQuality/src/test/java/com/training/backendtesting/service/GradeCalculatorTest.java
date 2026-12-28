package com.training.backendtesting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GradeCalculatorTest {

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @Test
    void calculatesGradeForValidMarks() {
        // Arrange
        int marks = 93;

        // Act
        String grade = gradeCalculator.calculateGrade(marks);

        // Assert
        assertEquals("A+", grade);
    }

    @Test
    void rejectsMarksBelowZero() {
        // Arrange
        int marks = -1;

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> gradeCalculator.calculateGrade(marks));
    }

    @Test
    void rejectsMarksAboveOneHundred() {
        // Arrange
        int marks = 101;

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> gradeCalculator.calculateGrade(marks));
    }
}
