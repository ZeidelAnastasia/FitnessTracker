package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.AuthResponseDTO;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.entity.User;
import com.example.fitnesstracker.repository.RefreshTokenRepository;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.security.RefreshTokenService;
import com.example.fitnesstracker.utils.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private RefreshTokenRepository repository;
    @Mock
    private UserService userService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerTest() {
        var request = TestDataFactory.registerRequest();
        User user = TestDataFactory.user();
        RefreshToken refreshToken = TestDataFactory.refreshToken(user);

        when(passwordEncoder.encode(request.getPassword()))
                .thenReturn("encodedPassword");

        when(jwtService.generateToken(request.getUsername()))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(any(User.class)))
                .thenReturn(refreshToken);

        AuthResponseDTO expected = TestDataFactory.authResponse();

        AuthResponseDTO actual = authService.register(request);

        assertEquals(expected, actual);

        verify(userService).checkUserNotExists(request.getUsername());
        verify(userService).save(any(User.class));
    }

    @Test
    void loginTest() {
        var request = TestDataFactory.loginRequest();
        User user = TestDataFactory.user();
        RefreshToken refreshToken = TestDataFactory.refreshToken(user);

        when(userService.getByUsername(request.getUsername()))
                .thenReturn(user);

        when(jwtService.generateToken(user.getUsername()))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn(refreshToken);

        AuthResponseDTO expected = TestDataFactory.authResponse();

        AuthResponseDTO actual = authService.login(request);

        assertEquals(expected, actual);

        verify(authenticationManager).authenticate(any());
    }

    @Test
    void refreshTest() {
        var request = TestDataFactory.refreshRequest();
        User user = TestDataFactory.user();
        RefreshToken token = TestDataFactory.refreshToken(user);

        when(repository.findByToken(request.getRefreshToken()))
                .thenReturn(Optional.of(token));

        when(jwtService.generateToken(user.getUsername()))
                .thenReturn("access-token");

        AuthResponseDTO expected = TestDataFactory.authResponse();

        AuthResponseDTO actual = authService.refresh(request);

        assertEquals(expected, actual);

        verify(refreshTokenService).verifyExpiration(token);
    }
}