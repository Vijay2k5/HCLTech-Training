package com.hcltech.studentapi.dto;

public record StudentResponseDTO(
        Long id,
        String fullName,
        String email,
        String department,
        Double marks,
        String grade) {
}
