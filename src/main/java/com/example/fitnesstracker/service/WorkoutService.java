package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.mapper.WorkoutMapper;
import com.example.fitnesstracker.repository.WorkoutRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;

    public WorkoutResponseDTO createWorkout(WorkoutRequestDTO requestDTO){
        Workout workout = workoutMapper.toEntity(requestDTO);
        Workout saveWorkout = workoutRepository.save(workout);
        return workoutMapper.toResponseDTO(saveWorkout);
    }

    public void deleteWorkout(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new RuntimeException("Workout not found"));
    }

    public WorkoutResponseDTO updateWorkout(Long id, WorkoutRequestDTO requestDTO){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new RuntimeException("Workout not found"));

        workout.setTitle(requestDTO.getTitle());
        workout.setType(requestDTO.getType());
        workout.setDate(requestDTO.getDate());
        workout.setDuration(requestDTO.getDuration());
        workout.setCalories(requestDTO.getCalories());

        Workout updateWorkout = workoutRepository.save(workout);
        return workoutMapper.toResponseDTO(updateWorkout);
    }

    public Page<WorkoutResponseDTO> getAllWorkouts(Pageable pageable){
        Page<Workout> workouts = workoutRepository.findAll(pageable);

        return workouts.map(workoutMapper::toResponseDTO);
    }

    public WorkoutResponseDTO getWorkoutById(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new RuntimeException("Workout not found"));

        return workoutMapper.toResponseDTO(workout);
    }
}
