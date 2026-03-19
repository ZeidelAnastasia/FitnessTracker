package com.example.fitnesstracker.security;

import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.service.S3Service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private WorkoutMapper workoutMapper;

    @MockitoBean
    private io.minio.MinioClient minioClient;

    @MockitoBean
    private S3Service s3Service;


    @Test
    void workoutsEndpointNotAuthenticated() throws Exception {
        mockMvc.perform(get("/workouts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mediaEndpointNotAuthenticated() throws Exception {
        mockMvc.perform(get("/media/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authEndpointsAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}