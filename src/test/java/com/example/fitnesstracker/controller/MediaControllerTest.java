package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.exception.MediaNotFoundException;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.service.MediaService;
import com.example.fitnesstracker.utils.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.core.io.Resource;

import org.springframework.http.MediaType;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void uploadImageTest() throws Exception {
        MockMultipartFile file = TestDataFactory.mockMultipartFile();
        MediaResponseDTO expectedResponse = TestDataFactory.mediaResponseDTO();

        when(mediaService.upload(eq(1L), any(MultipartFile.class))).thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(multipart("/media/1")
                        .file(file))
                .andExpect(status().isCreated())
                .andReturn();

        MediaResponseDTO actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                MediaResponseDTO.class
        );
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void uploadImageWorkoutNotFoundTest() throws Exception {
        MockMultipartFile file = TestDataFactory.mockMultipartFile();

        when(mediaService.upload(eq(1L), any(MultipartFile.class)))
                .thenThrow(new WorkoutNotFoundException(1L));

        mockMvc.perform(multipart("/media/1")
                        .file(file))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImageTest() throws Exception {
        InputStream mockInputStream = InputStream.nullInputStream();

        when(mediaService.getFile(1L)).thenReturn(mockInputStream);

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
        List<MediaResponseDTO> expectedList = TestDataFactory.mediaResponseDTOList();

        when(mediaService.getWorkoutMedia(1L)).thenReturn(expectedList);

        MvcResult result = mockMvc.perform(get("/media/1/media"))
                .andExpect(status().isOk())
                .andReturn();

        List<MediaResponseDTO> actualList = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, MediaResponseDTO.class)
        );
        assertEquals(expectedList, actualList);
    }

    @Test
    void getWorkoutMediaEmptyListTest() throws Exception {
        List<MediaResponseDTO> expectedList = List.of();

        when(mediaService.getWorkoutMedia(1L)).thenReturn(expectedList);

        MvcResult result = mockMvc.perform(get("/media/1/media"))
                .andExpect(status().isOk())
                .andReturn();

        List<MediaResponseDTO> actualList = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, MediaResponseDTO.class)
        );
        assertEquals(expectedList, actualList);
    }
}