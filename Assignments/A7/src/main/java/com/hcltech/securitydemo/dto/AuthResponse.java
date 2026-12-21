package com.hcltech.securitydemo.dto;

public record AuthResponse(String token, String username, String role) {
}
