package com.hcl.parking.auth.service;

import com.hcl.parking.auth.dto.AuthDtos.*;
import com.hcl.parking.auth.entity.AppUser;
import com.hcl.parking.auth.entity.Vehicle;
import com.hcl.parking.auth.repository.AppUserRepository;
import com.hcl.parking.auth.repository.VehicleRepository;
import com.hcl.parking.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository userRepository,
                       VehicleRepository vehicleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new IllegalStateException("Email is already registered.");
        }
        AppUser user = new AppUser();
        user.setFullName(req.fullName().strip());
        user.setEmail(req.email().strip().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        user.setPhone(req.phone());

        AppUser saved = userRepository.save(user);
        log.info("New user registered with id={} role={}", saved.getId(), saved.getRole());
        return issueTokens(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        AppUser user = userRepository.findByEmailIgnoreCase(req.email().strip())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        log.info("User logged in id={}", user.getId());
        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest req) {
        try {
            Claims claims = jwtService.parseAndValidate(req.refreshToken());
            if (!"REFRESH".equals(claims.get("type", String.class))) {
                throw new IllegalArgumentException("Invalid refresh token type.");
            }
            AppUser user = userRepository.findByEmailIgnoreCase(claims.getSubject())
                    .orElseThrow(() -> new IllegalArgumentException("User no longer exists."));
            return issueTokens(user);
        } catch (JwtException e) {
            throw new IllegalArgumentException("Refresh token is expired or invalid.");
        }
    }

    @Transactional
    public VehicleResponse addVehicle(Long userId, VehicleRequest req) {
        String normalizedPlate = req.plateNumber().strip().toUpperCase();
        if (vehicleRepository.existsByPlateNumberIgnoreCase(normalizedPlate)) {
            throw new IllegalStateException("Vehicle plate is already registered.");
        }
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Vehicle vehicle = new Vehicle();
        vehicle.setUser(user);
        vehicle.setPlateNumber(normalizedPlate);
        vehicle.setVehicleCategory(req.vehicleCategory().toUpperCase());
        vehicle.setModel(req.model().strip());

        Vehicle saved = vehicleRepository.save(vehicle);
        return new VehicleResponse(saved.getId(), saved.getPlateNumber(), saved.getVehicleCategory(), saved.getModel());
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getUserVehicles(Long userId) {
        return vehicleRepository.findByUserId(userId).stream()
                .map(v -> new VehicleResponse(v.getId(), v.getPlateNumber(), v.getVehicleCategory(), v.getModel()))
                .toList();
    }

    private AuthResponse issueTokens(AppUser user) {
        return new AuthResponse(
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}