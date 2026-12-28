package com.hcltech.testingdemo.service;

import com.hcltech.testingdemo.model.Student;
import com.hcltech.testingdemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository repository, GradeCalculator gradeCalculator) {
        this.repository = repository;
        this.gradeCalculator = gradeCalculator;
    }

    public String getStudentGrade(Long studentId) {
        Student student = repository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        return gradeCalculator.calculateGrade(student.marks());
    }

    public Student registerStudent(Student student) {
        if (student.marks() < 0 || student.marks() > 100) {
            throw new IllegalArgumentException("Invalid marks: " + student.marks());
        }
        return repository.save(student);
    }
}
