package com.hcl.parking.auth.dto;

import com.hcl.parking.auth.entity.Role;
import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 100) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 64) String password,
            @NotNull Role role,
            @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits") String phone
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RefreshRequest(
            @NotBlank String refreshToken
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            Long userId,
            String fullName,
            String email,
            Role role
    ) {}

    public record VehicleRequest(
            @NotBlank
            @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$",
                     message = "Invalid Indian vehicle registration plate format (e.g., TN67AB1234)")
            String plateNumber,
            @NotBlank @Pattern(regexp = "^(CAR|BIKE|EV)$", message = "Category must be CAR, BIKE, or EV")
            String vehicleCategory,
            @NotBlank @Size(max = 80) String model
    ) {}

    public record VehicleResponse(
            Long id,
            String plateNumber,
            String vehicleCategory,
            String model
    ) {}
}