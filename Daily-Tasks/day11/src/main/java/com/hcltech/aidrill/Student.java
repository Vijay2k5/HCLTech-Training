package com.hcltech.aidrill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Student {
    private final String rollNumber;
    private String name;
    private double gpa;
    private final List<String> enrolledCourses;

    public Student(String rollNumber, String name, double gpa, List<String> enrolledCourses) {
        if (rollNumber == null || rollNumber.isBlank()) {
            throw new IllegalArgumentException("Roll number must not be blank");
        }
        this.rollNumber = rollNumber.trim();
        setName(name);
        setGpa(gpa);
        this.enrolledCourses = (enrolledCourses == null)
                ? new ArrayList<>()
                : new ArrayList<>(enrolledCourses); // Defensive copy on input
    }

    public String getRollNumber() { return rollNumber; }
    public String getName() { return name; }
    public double getGpa() { return gpa; }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        this.name = name.trim();
    }

    public void setGpa(double gpa) {
        if (gpa < 0.0 || gpa > 10.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 10.0");
        }
        this.gpa = gpa;
    }

    public void enrollCourse(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code must not be blank");
        }
        String normalized = courseCode.trim().toUpperCase();
        if (!enrolledCourses.contains(normalized)) {
            enrolledCourses.add(normalized);
        }
    }

    // Prevents caller from mutating internal list via getEnrolledCourses().clear()
    public List<String> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return Objects.equals(rollNumber, student.rollNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rollNumber);
    }

    @Override
    public String toString() {
        return String.format("Student{roll='%s', name='%s', gpa=%.2f, courses=%s}",
                rollNumber, name, gpa, enrolledCourses);
    }
}