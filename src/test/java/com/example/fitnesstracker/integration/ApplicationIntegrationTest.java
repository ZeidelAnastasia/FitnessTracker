package com.example.fitnesstracker.integration;

import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.service.S3Service;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class ApplicationIntegrationTest {

    @MockitoBean
    private WorkoutMapper workoutMapper;

    @MockitoBean
    private io.minio.MinioClient minioClient;

    @MockitoBean
    private S3Service s3Service;

    @Test
    void contextLoads() {
    }
}