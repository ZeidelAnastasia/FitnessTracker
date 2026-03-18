package com.example.fitnesstracker.swagger;

import com.example.fitnesstracker.dto.AuthResponseDTO;
import com.example.fitnesstracker.dto.LoginRequestDTO;
import com.example.fitnesstracker.dto.RefreshRequestDTO;
import com.example.fitnesstracker.dto.RegisterRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;

public interface AuthApi {

    @Operation(summary = "Register user",
    description = "Register new user")
    ResponseEntity<AuthResponseDTO> register(RegisterRequestDTO request);

    @Operation(summary = "Login user",
    description = "Login user")
    ResponseEntity<AuthResponseDTO> login(LoginRequestDTO request);

    @Operation(summary = "Refresh token",
    description = "Refresh token")
    ResponseEntity<AuthResponseDTO> refresh(RefreshRequestDTO request);
}
