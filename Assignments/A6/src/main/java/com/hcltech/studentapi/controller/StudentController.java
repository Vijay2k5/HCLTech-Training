package com.hcltech.studentapi.controller;

import com.hcltech.studentapi.dto.*;
import com.hcltech.studentapi.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Student Management", description = "CRUD operations for student records")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Retrieve all students")
    public ResponseEntity<List<StudentResponseDTO>> getAllStudents() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a student by ID")
    public ResponseEntity<StudentResponseDTO> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new student record")
    public ResponseEntity<StudentResponseDTO> createStudent(@Valid @RequestBody StudentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Fully replace an existing student record")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDTO request) {
        return ResponseEntity.ok(service.updateStudent(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update an existing student record")
    public ResponseEntity<StudentResponseDTO> patchStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentPatchDTO request) {
        return ResponseEntity.ok(service.patchStudent(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student record by ID")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
