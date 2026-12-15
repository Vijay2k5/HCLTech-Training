package com.hcl.parking.auth.controller;

import com.hcl.parking.auth.dto.AuthDtos.*;
import com.hcl.parking.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Auth & Vehicles", description = "Registration, JWT Authentication, and Driver Vehicle Management")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    @Operation(summary = "Register a new Admin, Operator, or Driver")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.created(URI.create("/api/v1/users/" + response.userId())).body(response);
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Authenticate and receive JWT access + refresh tokens")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/auth/refresh")
    @Operation(summary = "Issue a fresh access token using a valid refresh token")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "Register a vehicle for the authenticated driver")
    public ResponseEntity<VehicleResponse> addVehicle(Authentication auth, @Valid @RequestBody VehicleRequest request) {
        Long userId = (Long) auth.getPrincipal();
        VehicleResponse created = authService.addVehicle(userId, request);
        return ResponseEntity.created(URI.create("/api/v1/vehicles/" + created.id())).body(created);
    }

    @GetMapping("/vehicles/me")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(summary = "List vehicles owned by the authenticated driver")
    public ResponseEntity<List<VehicleResponse>> myVehicles(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(authService.getUserVehicles(userId));
    }
}