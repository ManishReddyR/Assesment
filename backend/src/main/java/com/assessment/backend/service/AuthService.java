package com.assessment.backend.service;

import com.assessment.backend.dto.LoginRequest;
import com.assessment.backend.dto.LoginResponse;
import com.assessment.backend.dto.UserResponse;
import com.assessment.backend.entity.AppUser;
import com.assessment.backend.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.expiration-seconds}")
    private long expirationSeconds;

    public AuthService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository
            .findByEmailIgnoreCase(request.email())
            .orElseThrow(
                () -> new BadCredentialsException(
                    "Invalid email or password"
                )
            );

        boolean passwordMatches = passwordEncoder.matches(
            request.password(),
            user.getPassword()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException(
                "Invalid email or password"
            );
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("contact-assessment-api")
            .issuedAt(now)
            .expiresAt(expiresAt)
            .subject(user.getEmail())
            .claim("userId", user.getId())
            .build();

        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder
            .encode(JwtEncoderParameters.from(jwsHeader, claims))
            .getTokenValue();

        UserResponse userResponse = new UserResponse(
            user.getId(),
            user.getEmail()
        );

        return new LoginResponse(
            token,
            "Bearer",
            expirationSeconds,
            userResponse
        );
    }
}