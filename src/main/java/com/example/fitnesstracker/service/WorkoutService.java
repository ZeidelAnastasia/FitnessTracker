package com.example.fitnesstracker.service;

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
        return workoutMapper.toResponseDTO(saveWorkout);
    }

    public void deleteWorkout(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        workoutRepository.delete(workout);
    }

    public WorkoutResponseDTO updateWorkout(Long id, WorkoutRequestDTO requestDTO){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        workout.setTitle(requestDTO.getTitle());
        workout.setType(requestDTO.getType());
        workout.setDate(requestDTO.getDate());
        workout.setDuration(requestDTO.getDuration());
        workout.setCalories(requestDTO.getCalories());

        Workout updateWorkout = workoutRepository.save(workout);
        return workoutMapper.toResponseDTO(updateWorkout);
    }

    public Page<WorkoutResponseDTO> getAllWorkouts(
            String type,
            LocalDate dateFrom,
            LocalDate dateTo,
            Integer durationFrom,
            Integer durationTo,
            Pageable pageable
    ){
        Specification<Workout> spec = Specification
                .where(WorkoutSpecification.hasType(type))
                .and(WorkoutSpecification.dateAfter(dateFrom))
                .and(WorkoutSpecification.dateBefore(dateTo))
                .and(WorkoutSpecification.durationGreater(durationFrom))
                .and(WorkoutSpecification.durationLess(durationTo));

        Page<Workout> workouts = workoutRepository.findAll(spec, pageable);

        return workouts.map(workoutMapper::toResponseDTO);
    }

    public WorkoutResponseDTO getWorkoutById(Long id){
        Workout workout = workoutRepository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));

        return workoutMapper.toResponseDTO(workout);
    }
}
