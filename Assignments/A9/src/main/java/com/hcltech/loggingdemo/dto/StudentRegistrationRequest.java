package com.hcltech.loggingdemo.dto;

public record StudentRegistrationRequest(
        String studentId,
        String email,
        String password,
        Double marks) {
}
