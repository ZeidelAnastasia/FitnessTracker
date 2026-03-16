package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.repository.WorkoutRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class WorkoutServiceTest {

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private WorkoutMapper workoutMapper;

    @InjectMocks
    private WorkoutService workoutService;

    @Test
    void createWorkoutTest(){
        Workout workout = new Workout();
        workout.setTitle("Running");

        WorkoutRequestDTO workoutRequest = new WorkoutRequestDTO();
        workoutRequest.setTitle("Running");

        Workout saved = new Workout();
        saved.setId(1L);
        saved.setTitle("Running");

        WorkoutResponseDTO workoutResponse = new WorkoutResponseDTO();
        workoutResponse.setId(1L);
        workoutResponse.setTitle("Running");

        when(workoutMapper.toEntity(workoutRequest)).thenReturn(workout);
        when(workoutRepository.save(workout)).thenReturn(saved);
        when(workoutMapper.toResponseDTO(saved)).thenReturn(workoutResponse);

        WorkoutResponseDTO result = workoutService.createWorkout(workoutRequest);

        assertNotNull(result);
        assertEquals("Running", result.getTitle());
    }

    @Test
    void deleteWorkoutTest(){
        Workout workout = new Workout();
        workout.setId(1L);

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));

        workoutService.deleteWorkout(1L);

        verify(workoutRepository).delete(workout);
    }

    @Test
    void deleteWorkoutExceptionTest(){

        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> {
            workoutService.deleteWorkout(1L);
        });

        verify(workoutRepository, never()).delete(any(Workout.class));
    }

    @Test
    void updateWorkoutTest(){
        Workout workout = new Workout();
        workout.setId(1L);
        workout.setTitle("Old");

        WorkoutRequestDTO workoutRequest = new WorkoutRequestDTO();
        workoutRequest.setTitle("Updated");

        WorkoutResponseDTO workoutResponse = new WorkoutResponseDTO();
        workoutResponse.setId(1L);
        workoutResponse.setTitle("Updated");

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));
        when(workoutRepository.save(any())).thenReturn(workout);
        when(workoutMapper.toResponseDTO(workout)).thenReturn(workoutResponse);

        WorkoutResponseDTO result = workoutService.updateWorkout(1L, workoutRequest);

        assertEquals("Updated", result.getTitle());
    }

    @Test
    void updateWorkoutExceptionTest(){

        WorkoutRequestDTO request = new WorkoutRequestDTO();
        request.setTitle("Updated");

        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> {
            workoutService.updateWorkout(1L, request);
        });

        verify(workoutRepository, never()).save(any());
    }

    @Test
    void getWorkoutByIdTest (){
        Workout workout = new Workout();
        workout.setId(1L);
        workout.setTitle("Running");

        WorkoutResponseDTO workoutResponse = new WorkoutResponseDTO();
        workoutResponse.setId(1L);
        workoutResponse.setTitle("Running");

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));
        when(workoutMapper.toResponseDTO(workout)).thenReturn(workoutResponse);

        WorkoutResponseDTO result = workoutService.getWorkoutById(1L);

        assertEquals("Running", result.getTitle());
    }

    @Test
    void getWorkoutByIdExceptionTest(){

        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> {
            workoutService.getWorkoutById(1L);
        });
    }

    @Test
    void getAllWorkoutsTest(){
        Pageable pageable = PageRequest.of(0, 10);

        Workout workout = new Workout();
        workout.setTitle("Running");

        Page<Workout> page = new PageImpl<>(List.of(workout));

        WorkoutResponseDTO workoutResponse = new WorkoutResponseDTO();
        workoutResponse.setTitle("Running");

        when(workoutRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(page);

        when(workoutMapper.toResponseDTO(workout)).thenReturn(workoutResponse);

        Page<WorkoutResponseDTO> result = workoutService.getAllWorkouts(
                null, null, null, null, null, pageable
        );

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getAllWorkoutsEmptyTest(){

        Pageable pageable = PageRequest.of(0,10);

        Page<Workout> page = new PageImpl<>(List.of());

        when(workoutRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        Page<WorkoutResponseDTO> result = workoutService.getAllWorkouts(
                null,null,null,null,null,pageable);

        assertTrue(result.isEmpty());
    }
}
