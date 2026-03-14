package com.example.fitnesstracker.mapper;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import org.springframework.stereotype.Component;

@Component
public class WorkoutMapper {

    public Workout toEntity(WorkoutRequestDTO dto) {
        if (dto == null)
            return null;
        Workout workout = new Workout();
        workout.setTitle(dto.getTitle());
        workout.setType(dto.getType());
        workout.setDate(dto.getDate());
        workout.setDuration(dto.getDuration());
        workout.setCalories(dto.getCalories());

        return workout;
    }

    public WorkoutResponseDTO toResponseDTO(Workout workout) {
        if (workout == null)
            return null;
        WorkoutResponseDTO dto = new WorkoutResponseDTO();
        dto.setId(workout.getId());
        dto.setTitle(workout.getTitle());
        dto.setType(workout.getType());
        dto.setDate(workout.getDate());
        dto.setDuration(workout.getDuration());
        dto.setCalories(workout.getCalories());

        return dto;
    }
}
