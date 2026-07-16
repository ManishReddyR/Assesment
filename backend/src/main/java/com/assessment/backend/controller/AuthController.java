package com.assessment.backend.controller;

import com.assessment.backend.dto.LoginRequest;
import com.assessment.backend.dto.LoginResponse;
import com.assessment.backend.dto.UserResponse;
import com.assessment.backend.entity.AppUser;
import com.assessment.backend.repository.AppUserRepository;
import com.assessment.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;

    public AuthController(
            AuthService authService,
            AppUserRepository userRepository) {

        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            Jwt jwt) {

        AppUser user = userRepository
            .findByEmailIgnoreCase(jwt.getSubject())
            .orElseThrow();

        return ResponseEntity.ok(
            new UserResponse(
                user.getId(),
                user.getEmail()
            )
        );
    }
}