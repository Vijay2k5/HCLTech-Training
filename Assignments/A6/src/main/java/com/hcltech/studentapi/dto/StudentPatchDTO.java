package com.hcltech.studentapi.dto;

import jakarta.validation.constraints.*;

public record StudentPatchDTO(
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters") String fullName,

        @Email(message = "Must be a valid email address") String email,

        String department,

        @DecimalMin(value = "0.0", message = "Marks cannot be less than 0") @DecimalMax(value = "100.0", message = "Marks cannot exceed 100") Double marks) {
}
