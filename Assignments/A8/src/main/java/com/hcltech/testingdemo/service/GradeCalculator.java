package com.hcltech.testingdemo.service;

import org.springframework.stereotype.Component;

@Component
public class GradeCalculator {

    public String calculateGrade(double marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100: " + marks);
        }
        if (marks >= 75)
            return "Distinction";
        if (marks >= 50)
            return "Pass";
        return "Fail";
    }
}
