package com.hcltech.securitydemo.controller;

import com.hcltech.securitydemo.dto.AuthRequest;
import com.hcltech.securitydemo.dto.AuthResponse;
import com.hcltech.securitydemo.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoSecurityController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public DemoSecurityController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Public Login Endpoint
    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserDetails user = (UserDetails) auth.getPrincipal();
        String token = jwtService.generateToken(user);
        String role = user.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), role));
    }

    // Public Endpoint #1
    @GetMapping("/public/health")
    public Map<String, String> publicHealth() {
        return Map.of("status", "UP", "access", "Public endpoint accessible without token");
    }

    // Protected Endpoint #1 (Accessible by ROLE_STUDENT and ROLE_ADMIN)
    @GetMapping("/student/profile")
    public Map<String, String> studentProfile(Authentication auth) {
        return Map.of(
                "user", auth.getName(),
                "message", "Welcome to the Student Portal (Protected by STUDENT/ADMIN role)");
    }

    // Protected Endpoint #2 (Accessible ONLY by ROLE_ADMIN)
    @GetMapping("/admin/reports")
    public Map<String, String> adminReports(Authentication auth) {
        return Map.of(
                "admin", auth.getName(),
                "message", "Confidential Admin Analytics Report (Protected by ADMIN role only)");
    }
}
