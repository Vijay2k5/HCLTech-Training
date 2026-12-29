package com.hcltech.loggingdemo.controller;

import com.hcltech.loggingdemo.dto.StudentRegistrationRequest;
import com.hcltech.loggingdemo.service.StudentRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentLoggingController {

    private final StudentRegistrationService service;

    public StudentLoggingController(StudentRegistrationService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody StudentRegistrationRequest request) {
        try {
            String message = service.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", message));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal service error occurred"));
        }
    }
}
