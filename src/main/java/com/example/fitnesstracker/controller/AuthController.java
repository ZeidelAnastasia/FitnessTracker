package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.AuthResponseDTO;
import com.example.fitnesstracker.dto.LoginRequestDTO;
import com.example.fitnesstracker.dto.RefreshRequestDTO;
import com.example.fitnesstracker.dto.RegisterRequestDTO;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.repository.RefreshTokenRepository;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.security.RefreshTokenService;
import com.example.fitnesstracker.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Authentication", description = "Authentication API")
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository repository;

    @Operation(summary = "Login user",
            description = "Login user")
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(
            @Valid @RequestBody RegisterRequestDTO request
    ){
        AuthResponseDTO response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Login and receive tokens",
        description = "Login tokens")
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @RequestBody LoginRequestDTO request
    ){
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Refresh token",
        description = "Refresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(
            @RequestBody RefreshRequestDTO request
    ){
        RefreshToken token = repository.findByToken(request.getRefreshToken()).orElseThrow();

        refreshTokenService.verifyExpiration(token);

        String accessToken = jwtService.generateToken(token.getUser().getUsername());

        return ResponseEntity.ok(new AuthResponseDTO(accessToken, token.getToken()));
    }
}
