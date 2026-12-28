package com.training.backendtesting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradeCalculatorParameterizedTest {

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
            "0, F",
            "49, F",
            "50, B",
            "74, B",
            "75, A",
            "90, A+",
            "100, A+"
    })
    void calculatesGradeAtEveryBoundary(int marks, String expectedGrade) {
        // Arrange, Act
        String actualGrade = gradeCalculator.calculateGrade(marks);

        // Assert
        assertEquals(expectedGrade, actualGrade);
    }
}
