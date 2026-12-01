package com.hcltech.aidrill;

import java.util.List;

public class DrillApp {
    public static void main(String[] args) {
        StudentService service = new StudentService();
        service.registerStudent(new Student("CS101", "Ananya", 9.2, List.of("CS201")));
        service.registerStudent(new Student("CS102", "Karthik", 8.7, List.of("CS201", "MA202")));
        service.registerStudent(new Student("CS103", "Priya", 9.6, List.of("CS203")));

        service.enrollInCourse("CS101", "CS205");

        System.out.println("Top 2 Performers:");
        service.getTopPerformers(2).forEach(System.out::println);

        // Verify defensive encapsulation (must throw UnsupportedOperationException)
        try {
            service.findByRollNumber("CS101").orElseThrow().getEnrolledCourses().add("HACK101");
        } catch (UnsupportedOperationException e) {
            System.out.println("Encapsulation verified: external mutation blocked.");
        }
    }
}