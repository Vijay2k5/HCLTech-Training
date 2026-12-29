package com.hcltech.loggingdemo.service;

import com.hcltech.loggingdemo.dto.StudentRegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(StudentRegistrationService.class);

    public String register(StudentRegistrationRequest request) {
        // Validation failure -> WARN level (no password or raw email logged)
        if (request.studentId() == null || request.studentId().isBlank()) {
            log.warn("Registration rejected: reason=MISSING_STUDENT_ID");
            throw new IllegalArgumentException("Student ID is required");
        }
        if (request.marks() == null || request.marks() < 0 || request.marks() > 100) {
            log.warn("Registration rejected: studentId={} reason=INVALID_MARKS", request.studentId());
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }

        // Simulated service failure -> ERROR level
        if ("FAIL-500".equalsIgnoreCase(request.studentId())) {
            RuntimeException dbEx = new RuntimeException("Simulated database connection timeout");
            log.error("Service failure while registering studentId={}", request.studentId(), dbEx);
            throw dbEx;
        }

        // Success -> INFO level (sanitized: password, tokens, and PII omitted)
        log.info("Student registered successfully: studentId={}", request.studentId());
        return "Registered studentId=" + request.studentId();
    }
}
