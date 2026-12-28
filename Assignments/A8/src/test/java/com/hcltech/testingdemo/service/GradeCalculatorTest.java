package com.hcltech.testingdemo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @ParameterizedTest(name = "Marks {0} should return grade {1}")
    @CsvSource({
            "0,   Fail",
            "49,  Fail",
            "50,  Pass",
            "74,  Pass",
            "75,  Distinction",
            "100, Distinction"
    })
    void testBoundaryMarks(double marks, String expectedGrade) {
        assertEquals(expectedGrade, calculator.calculateGrade(marks));
    }

    @ParameterizedTest
    @ValueSource(doubles = { -1.0, -0.01, 100.01, 150.0 })
    void testInvalidMarksThrowsException(double invalidMarks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(invalidMarks));
    }
}
