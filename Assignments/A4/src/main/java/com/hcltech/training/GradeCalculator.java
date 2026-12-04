package com.hcltech.training;

import org.apache.commons.lang3.StringUtils;

public class GradeCalculator {

    public static String formatStudentName(String rawName) {
        if (StringUtils.isBlank(rawName)) {
            throw new IllegalArgumentException("Student name cannot be blank");
        }
        return StringUtils.capitalize(rawName.trim().toLowerCase());
    }

    // Deliberate logical defect: integer division truncates to 0 before multiplying
    // by 100
    public static double calculatePercentageBuggy(int obtainedMarks, int totalMarks) {
        if (totalMarks <= 0 || obtainedMarks < 0 || obtainedMarks > totalMarks) {
            throw new IllegalArgumentException("Invalid marks range");
        }
        return (obtainedMarks / totalMarks) * 100.0;
    }

    // Corrected implementation
    public static double calculatePercentageFixed(int obtainedMarks, int totalMarks) {
        if (totalMarks <= 0 || obtainedMarks < 0 || obtainedMarks > totalMarks) {
            throw new IllegalArgumentException("Invalid marks range");
        }
        return ((double) obtainedMarks / totalMarks) * 100.0;
    }

    public static void main(String[] args) {
        String student = formatStudentName("  vIjAyArAgAvAn  ");
        System.out.println("Student: " + student);
        System.out.println("Buggy Percentage (Expected 85.0): " + calculatePercentageBuggy(425, 500));
        System.out.println("Fixed Percentage (Expected 85.0): " + calculatePercentageFixed(425, 500));
    }
}
