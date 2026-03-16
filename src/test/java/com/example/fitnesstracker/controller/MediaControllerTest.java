package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.exception.GlobalExceptionHandler;
import com.example.fitnesstracker.exception.MediaNotFoundException;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.service.MediaService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import org.springframework.http.MediaType;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MediaController.class)
class MediaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MediaService mediaService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }


    @Test
    void uploadImageTest() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test image".getBytes()
        );

        MediaResponseDTO response = new MediaResponseDTO(
                1L,
                "test.jpg",
                "/media/1",
                1L,
                LocalDateTime.now()
        );

        when(mediaService.upload(eq(1L), any(MultipartFile.class))).thenReturn(response);

        mockMvc.perform(multipart("/media/1")
                        .file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fileName").value("test.jpg"));
    }


    @Test
    void uploadImageWorkoutNotFoundTest() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "test".getBytes()
        );

        when(mediaService.upload(eq(1L), any(MultipartFile.class))).thenThrow(new WorkoutNotFoundException(1L));

        mockMvc.perform(multipart("/media/1")
                        .file(file))
                .andExpect(status().isNotFound());
    }


    @Test
    void getImageTest() throws Exception {

        Resource resource = new ByteArrayResource("image".getBytes());

        when(mediaService.getFile(1L)).thenReturn(resource);

        mockMvc.perform(get("/media/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }


    @Test
    void getImageNotFoundTest() throws Exception {

        when(mediaService.getFile(1L)).thenThrow(new MediaNotFoundException(1L));

        mockMvc.perform(get("/media/1"))
                .andExpect(status().isNotFound());
    }


    @Test
    void getWorkoutMediaTest() throws Exception {

        MediaResponseDTO media = new MediaResponseDTO(
                1L,
                "test.jpg",
                "/media/1",
                1L,
                LocalDateTime.now()
        );

        List<MediaResponseDTO> mediaList = List.of(media);

        when(mediaService.getWorkoutMedia(1L)).thenReturn(mediaList);

        mockMvc.perform(get("/media/1/media"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fileName").value("test.jpg"));
    }


    @Test
    void getWorkoutMediaEmptyListTest() throws Exception {

        when(mediaService.getWorkoutMedia(1L)).thenReturn(List.of());

        mockMvc.perform(get("/media/1/media"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}