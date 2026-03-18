package com.example.fitnesstracker.mapper;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.entity.Workout;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface WorkoutMapper {

    Workout toEntity(WorkoutRequestDTO dto);

    WorkoutResponseDTO toDto(Workout workout);

    void updateWorkout(WorkoutRequestDTO dto, @MappingTarget Workout workout);
}