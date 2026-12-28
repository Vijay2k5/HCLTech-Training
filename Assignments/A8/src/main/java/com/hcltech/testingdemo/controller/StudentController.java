package com.hcltech.testingdemo.controller;

import com.hcltech.testingdemo.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{id}/grade")
    public ResponseEntity<Map<String, Object>> getGrade(@PathVariable Long id) {
        String grade = studentService.getStudentGrade(id);
        return ResponseEntity.ok(Map.of("studentId", id, "grade", grade));
    }
}
