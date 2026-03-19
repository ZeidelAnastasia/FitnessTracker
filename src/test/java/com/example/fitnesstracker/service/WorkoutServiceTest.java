package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.repository.WorkoutRepository;
import com.example.fitnesstracker.utils.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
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

    @Captor
    private ArgumentCaptor<Workout> workoutCaptor;

    @Test
    void createWorkoutTest() {
        WorkoutRequestDTO request = TestDataFactory.workoutRequestDTO();
        Workout workout = TestDataFactory.workout();
        Workout savedWorkout = TestDataFactory.workout();
        savedWorkout.setId(1L);
        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO();

        when(workoutMapper.toEntity(request)).thenReturn(workout);
        when(workoutRepository.save(workout)).thenReturn(savedWorkout);
        when(workoutMapper.toDto(savedWorkout)).thenReturn(expectedResponse);

        WorkoutResponseDTO actualResponse = workoutService.createWorkout(request);

        assertEquals(expectedResponse, actualResponse);
        verify(workoutMapper).toEntity(request);
        verify(workoutRepository).save(workout);
        verify(workoutMapper).toDto(savedWorkout);
    }

    @Test
    void deleteWorkoutTest() {
        Workout workout = TestDataFactory.workout();

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));

        workoutService.deleteWorkout(1L);

        verify(workoutRepository).findById(1L);
        verify(workoutRepository).delete(workout);
    }

    @Test
    void deleteWorkoutNotFoundTest() {
        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> workoutService.deleteWorkout(1L));

        verify(workoutRepository).findById(1L);
        verify(workoutRepository, never()).delete((Workout) any());
    }

    @Test
    void updateWorkoutTest() {
        Workout existingWorkout = TestDataFactory.workout();
        existingWorkout.setTitle("Old Title");

        WorkoutRequestDTO request = TestDataFactory.workoutRequestDTO("Updated Title", "Evening run", 45, 400);
        Workout updatedWorkout = TestDataFactory.workout();
        updatedWorkout.setTitle("Updated Title");
        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO(1L, "Updated Title");

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(existingWorkout));
        when(workoutRepository.save(existingWorkout)).thenReturn(updatedWorkout);
        when(workoutMapper.toDto(updatedWorkout)).thenReturn(expectedResponse);

        WorkoutResponseDTO actualResponse = workoutService.updateWorkout(1L, request);

        assertEquals(expectedResponse, actualResponse);
        verify(workoutRepository).findById(1L);
        verify(workoutMapper).updateWorkout(request, existingWorkout);
        verify(workoutRepository).save(existingWorkout);
        verify(workoutMapper).toDto(updatedWorkout);
    }

    @Test
    void updateWorkoutNotFoundTest() {
        WorkoutRequestDTO request = TestDataFactory.workoutRequestDTO();

        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> workoutService.updateWorkout(1L, request));

        verify(workoutRepository).findById(1L);
        verify(workoutRepository, never()).save(any());
    }

    @Test
    void getWorkoutByIdTest() {
        Workout workout = TestDataFactory.workout();
        WorkoutResponseDTO expectedResponse = TestDataFactory.workoutResponseDTO();

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));
        when(workoutMapper.toDto(workout)).thenReturn(expectedResponse);

        WorkoutResponseDTO actualResponse = workoutService.getWorkoutById(1L);

        assertEquals(expectedResponse, actualResponse);
        verify(workoutRepository).findById(1L);
        verify(workoutMapper).toDto(workout);
    }

    @Test
    void getWorkoutByIdNotFoundTest() {
        when(workoutRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class, () -> workoutService.getWorkoutById(1L));

        verify(workoutRepository).findById(1L);
    }

    @Test
    void getAllWorkoutsTest() {
        WorkoutFilterDTO filter = new WorkoutFilterDTO();
        Pageable pageable = PageRequest.of(0, 10);
        Workout workout = TestDataFactory.workout();
        Page<Workout> workoutPage = new PageImpl<>(List.of(workout), pageable, 1);
        WorkoutResponseDTO responseDTO = TestDataFactory.workoutResponseDTO();
        Page<WorkoutResponseDTO> expectedPage = new PageImpl<>(List.of(responseDTO), pageable, 1);

        when(workoutRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(workoutPage);
        when(workoutMapper.toDto(workout)).thenReturn(responseDTO);

        Page<WorkoutResponseDTO> actualPage = workoutService.getAllWorkouts(filter, pageable);

        assertEquals(expectedPage.getContent(), actualPage.getContent());
        assertEquals(expectedPage.getTotalElements(), actualPage.getTotalElements());
        verify(workoutRepository).findAll(any(Specification.class), eq(pageable));
        verify(workoutMapper).toDto(workout);
    }

    @Test
    void getAllWorkoutsEmptyTest() {
        WorkoutFilterDTO filter = new WorkoutFilterDTO();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Workout> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(workoutRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        Page<WorkoutResponseDTO> result = workoutService.getAllWorkouts(filter, pageable);

        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(workoutRepository).findAll(any(Specification.class), eq(pageable));
    }
}
