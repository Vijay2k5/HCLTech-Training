package com.hcltech.studentapi.dto;

import jakarta.validation.constraints.*;

public record StudentRequestDTO(
        @NotBlank(message = "Full name is required") @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters") String fullName,

        @NotBlank(message = "Email is required") @Email(message = "Must be a valid email address") String email,

        @NotBlank(message = "Department is required") String department,

        @NotNull(message = "Marks are required") @DecimalMin(value = "0.0", message = "Marks cannot be less than 0") @DecimalMax(value = "100.0", message = "Marks cannot exceed 100") Double marks) {
}
