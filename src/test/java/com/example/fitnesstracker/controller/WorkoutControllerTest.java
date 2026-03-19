package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.service.WorkoutService;
import com.example.fitnesstracker.utils.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkoutController.class)
class WorkoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutService workoutService;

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
    void createWorkoutTest() throws Exception {

        WorkoutRequestDTO request = TestDataFactory.workoutRequestDTO();
        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO();

        when(workoutService.createWorkout(any(WorkoutRequestDTO.class)))
                .thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(post("/workouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        WorkoutResponseDTO actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                WorkoutResponseDTO.class
        );
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void deleteWorkoutTest() throws Exception {

        doNothing().when(workoutService).deleteWorkout(1L);

        mockMvc.perform(delete("/workouts/1"))
                .andExpect(status().isNoContent());

        verify(workoutService).deleteWorkout(1L);
    }

    @Test
    void deleteWorkoutNotFoundTest() throws Exception {

        doThrow(new WorkoutNotFoundException(1L))
                .when(workoutService).deleteWorkout(1L);

        mockMvc.perform(delete("/workouts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateWorkoutTest() throws Exception {

        WorkoutRequestDTO request = TestDataFactory.workoutRequestDTO("Updated", "Evening run", 45, 400);
        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO(1L, "Updated");

        when(workoutService.updateWorkout(eq(1L), any(WorkoutRequestDTO.class)))
                .thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(put("/workouts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        WorkoutResponseDTO actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                WorkoutResponseDTO.class
        );
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void getWorkoutByIdTest() throws Exception {

        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO();

        when(workoutService.getWorkoutById(1L)).thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(get("/workouts/1"))
                .andExpect(status().isOk())
                .andReturn();

        WorkoutResponseDTO actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                WorkoutResponseDTO.class
        );
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void getWorkoutByIdNotFoundTest() throws Exception {

        when(workoutService.getWorkoutById(1L))
                .thenThrow(new WorkoutNotFoundException(1L));

        mockMvc.perform(get("/workouts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllWorkoutsTest() throws Exception {
        Page<WorkoutResponseDTO> expectedPage = TestDataFactory.workoutResponsePage();

        when(workoutService.getAllWorkouts(any(WorkoutFilterDTO.class), any()))
                .thenReturn(expectedPage);

        MvcResult result = mockMvc.perform(post("/workouts/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WorkoutFilterDTO())))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();

        assertTrue(jsonResponse.contains("\"content\":["));
        assertTrue(jsonResponse.contains("\"totalElements\":1"));
    }

    @Test
    void getAllWorkoutsWithFiltersTest() throws Exception {
        WorkoutFilterDTO filter = TestDataFactory.workoutFilterDTO("Running", 10, 60);
        Page<WorkoutResponseDTO> expectedPage = TestDataFactory.workoutResponsePage();

        when(workoutService.getAllWorkouts(any(WorkoutFilterDTO.class), any()))
                .thenReturn(expectedPage);

        MvcResult result = mockMvc.perform(post("/workouts/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(filter)))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();

        assertTrue(jsonResponse.contains("\"content\":["));
        assertTrue(jsonResponse.contains("\"totalElements\":1"));
    }

    @Test
    void getAllWorkoutsEmptyFilterTest() throws Exception {
        Page<WorkoutResponseDTO> expectedPage = TestDataFactory.workoutResponsePage();

        when(workoutService.getAllWorkouts(any(WorkoutFilterDTO.class), any()))
                .thenReturn(expectedPage);

        MvcResult result = mockMvc.perform(post("/workouts/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();

        assertTrue(jsonResponse.contains("\"content\":["));
        assertTrue(jsonResponse.contains("\"totalElements\":1"));
    }

    @Test
    void getAllWorkoutsEmptyResultTest() throws Exception {
        Page<WorkoutResponseDTO> expectedPage = TestDataFactory.emptyWorkoutResponsePage();

        when(workoutService.getAllWorkouts(any(WorkoutFilterDTO.class), any()))
                .thenReturn(expectedPage);

        MvcResult result = mockMvc.perform(post("/workouts/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WorkoutFilterDTO())))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = result.getResponse().getContentAsString();

        assertTrue(jsonResponse.contains("\"content\":[]"));
        assertTrue(jsonResponse.contains("\"totalElements\":0"));
    }
}