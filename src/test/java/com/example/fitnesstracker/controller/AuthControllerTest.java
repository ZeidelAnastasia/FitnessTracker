package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.LoginRequestDTO;
import com.example.fitnesstracker.dto.RefreshRequestDTO;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.entity.User;
import com.example.fitnesstracker.dto.AuthResponseDTO;
import com.example.fitnesstracker.dto.RegisterRequestDTO;
import com.example.fitnesstracker.repository.RefreshTokenRepository;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.security.RefreshTokenService;
import com.example.fitnesstracker.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private RefreshTokenRepository refreshTokenRepository;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void registerTest() throws Exception {

        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("user");
        request.setPassword("123");

        AuthResponseDTO response = new AuthResponseDTO("access-token","refresh-token");

        when(authService.register(any(RegisterRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void loginTest() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("user");
        request.setPassword("123");

        AuthResponseDTO response =
                new AuthResponseDTO("access-token","refresh-token");

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void refreshTest() throws Exception {

        RefreshRequestDTO request = new RefreshRequestDTO();
        request.setRefreshToken("refresh-token");

        User user = new User();
        user.setUsername("user");

        RefreshToken token = new RefreshToken();
        token.setToken("refresh-token");
        token.setUser(user);

        when(refreshTokenRepository.findByToken("refresh-token")).thenReturn(Optional.of(token));

        when(jwtService.generateToken("user")).thenReturn("new-access-token");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"));
    }

    @Test
    void refreshExceptionTest() throws Exception {

        RefreshRequestDTO request = new RefreshRequestDTO();
        request.setRefreshToken("invalid-token");

        when(refreshTokenRepository.findByToken("invalid-token")).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }
}