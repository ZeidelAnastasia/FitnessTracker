package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.security.JwtService;
import com.example.fitnesstracker.service.WorkoutService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

        WorkoutRequestDTO request = new WorkoutRequestDTO();
        request.setTitle("Running");
        request.setType("Morning run");
        request.setDuration(30);
        request.setCalories(300);
        request.setDate(LocalDate.now());

        WorkoutResponseDTO response = new WorkoutResponseDTO();
        response.setId(1L);
        response.setTitle("Running");
        request.setType("Morning run");
        request.setDuration(30);
        request.setCalories(300);
        request.setDate(LocalDate.now());

        when(workoutService.createWorkout(any(WorkoutRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/workouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Running"));
    }


    @Test
    void deleteWorkoutTest() throws Exception {

        doNothing().when(workoutService).deleteWorkout(1L);

        mockMvc.perform(delete("/workouts/1"))
                .andExpect(status().isNoContent());

        verify(workoutService).deleteWorkout(1L);
    }


    @Test
    void updateWorkoutTest() throws Exception {

        WorkoutRequestDTO request = new WorkoutRequestDTO();
        request.setTitle("Updated");
        request.setType("Morning run");
        request.setDuration(30);
        request.setCalories(300);
        request.setDate(LocalDate.now());

        WorkoutResponseDTO response = new WorkoutResponseDTO();
        response.setId(1L);
        response.setTitle("Updated");
        request.setType("Morning run");
        request.setDuration(30);
        request.setCalories(300);
        request.setDate(LocalDate.now());

        when(workoutService.updateWorkout(eq(1L), any(WorkoutRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(put("/workouts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }


    @Test
    void getWorkoutByIdTest() throws Exception {

        WorkoutResponseDTO response = new WorkoutResponseDTO();
        response.setId(1L);
        response.setTitle("Running");

        when(workoutService.getWorkoutById(1L)).thenReturn(response);

        mockMvc.perform(get("/workouts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Running"));
    }


    @Test
    void getAllWorkoutsTest() throws Exception {

        WorkoutResponseDTO workout = new WorkoutResponseDTO();
        workout.setId(1L);
        workout.setTitle("Running");

        Page<WorkoutResponseDTO> page =
                new PageImpl<>(List.of(workout));

        when(workoutService.getAllWorkouts(
                any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/workouts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Running"));
    }


    @Test
    void getAllWorkoutsWithFiltersTest() throws Exception {

        Page<WorkoutResponseDTO> page = new PageImpl<>(List.of());

        when(workoutService.getAllWorkouts(
                any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/workouts")
                        .param("type", "Running")
                        .param("durationFrom", "10")
                        .param("durationTo", "60"))
                .andExpect(status().isOk());
    }


    @Test
    void getWorkoutByIdNotFoundTest() throws Exception {

        when(workoutService.getWorkoutById(1L))
                .thenThrow(new WorkoutNotFoundException(1L));

        mockMvc.perform(get("/workouts/1"))
                .andExpect(status().isNotFound());
    }


    @Test
    void deleteWorkoutNotFoundTest() throws Exception {

        doThrow(new WorkoutNotFoundException(1L))
                .when(workoutService).deleteWorkout(1L);

        mockMvc.perform(delete("/workouts/1"))
                .andExpect(status().isNotFound());
    }
}