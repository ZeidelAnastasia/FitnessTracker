package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.repository.WorkoutRepository;
import com.example.fitnesstracker.specification.WorkoutSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@AllArgsConstructor
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;

    public WorkoutResponseDTO createWorkout(WorkoutRequestDTO requestDTO){
        Workout workout = workoutMapper.toEntity(requestDTO);
        Workout saveWorkout = workoutRepository.save(workout);
        return workoutMapper.toDto(saveWorkout);
    }

    public void deleteWorkout(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        workoutRepository.delete(workout);
    }

    public WorkoutResponseDTO updateWorkout(Long id, WorkoutRequestDTO requestDTO){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        workoutMapper.updateWorkout(requestDTO, workout);

        Workout updateWorkout = workoutRepository.save(workout);
        return workoutMapper.toDto(updateWorkout);
    }

    public Page<WorkoutResponseDTO> getAllWorkouts(
            WorkoutFilterDTO filter,
            Pageable pageable
    ) {
        Specification<Workout> spec = WorkoutSpecification.build(filter);

        Page<Workout> workouts = workoutRepository.findAll(spec, pageable);

        return workouts.map(workoutMapper::toDto);
    }

    public WorkoutResponseDTO getWorkoutById(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        return workoutMapper.toDto(workout);
    }
}
