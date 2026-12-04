package com.hcltech.training;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    @Test
    void testFormatStudentName() {
        assertEquals("Aarav", GradeCalculator.formatStudentName("  aArAv  "));
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.formatStudentName("   "));
    }

    @Test
    void testCalculatePercentageFixed() {
        assertEquals(85.0, GradeCalculator.calculatePercentageFixed(425, 500), 0.001);
        assertEquals(0.0, GradeCalculator.calculatePercentageFixed(0, 500), 0.001);
        assertEquals(100.0, GradeCalculator.calculatePercentageFixed(500, 500), 0.001);
    }
}
