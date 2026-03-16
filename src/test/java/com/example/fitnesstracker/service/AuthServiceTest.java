package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.AuthResponseDTO;
import com.example.fitnesstracker.dto.LoginRequestDTO;
import com.example.fitnesstracker.dto.RegisterRequestDTO;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.entity.User;
import com.example.fitnesstracker.repository.UserRepository;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.security.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerTest(){
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("user");
        request.setPassword("123");

        User user = new User();
        user.setUsername("user");
        user.setPassword("encoded");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token");

        when(userRepository.findByUsername("user")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123")).thenReturn("encoded");
        when(jwtService.generateToken("user")).thenReturn("access-token");
        when(refreshTokenService.createRefreshToken(any())).thenReturn(refreshToken);

        AuthResponseDTO response = authService.register(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
    }

    @Test
    void registerExceptionTest(){
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("user");
        request.setPassword("123");

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginTest(){
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("user");
        request.setPassword("123");

        User user = new User();
        user.setUsername("user");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-token");

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("user"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn(refreshToken);

        AuthResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("user", "123")
        );
    }

    @Test
    void loginExceptionTest(){
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setUsername("user");
        loginRequest.setPassword("123");

        when(userRepository.findByUsername("user")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> authService.login(loginRequest));
    }
}
