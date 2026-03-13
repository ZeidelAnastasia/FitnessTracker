package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/workouts")
@Tag(name = "Workouts", description = "API for managing workouts")
@AllArgsConstructor
public class WorkoutController {
    private final WorkoutService workoutService;

    @Operation(summary = "Create workout",
        description = "Creates a new workout")
    @PostMapping
    public ResponseEntity<WorkoutResponseDTO> createWorkout(
            @Valid
            @RequestBody WorkoutRequestDTO workoutRequestDTO
    ){
        WorkoutResponseDTO workout = workoutService.createWorkout(workoutRequestDTO);
        return new ResponseEntity<>(workout, HttpStatus.CREATED);
    }

    @Operation(summary = "Delete workout",
            description = "Deletes workout by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkout(
            @Parameter(description = "Workout ID")
            @PathVariable Long id
    ){
        workoutService.deleteWorkout(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update workout",
        description = "Updates existing workout")
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutResponseDTO> updateWorkout(
            @Parameter(description = "Workout ID")
            @PathVariable Long id,
            @Valid
            @RequestBody WorkoutRequestDTO workoutRequestDTO
    ){
        WorkoutResponseDTO workout = workoutService.updateWorkout(id, workoutRequestDTO);
        return ResponseEntity.ok(workout);
    }

    @Operation(summary = "Get all works",
            description = "Returns paginated list of workouts")
    @GetMapping
    public ResponseEntity<Page<WorkoutResponseDTO>> getAllWorkouts (
            @RequestParam(required = false) String type,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Integer durationFrom,
            @RequestParam(required = false) Integer durationTo,
            Pageable pageable
    ){
        Page<WorkoutResponseDTO> workouts = workoutService.getAllWorkouts(
                type, dateFrom, dateTo, durationFrom, durationTo, pageable);
        return ResponseEntity.ok(workouts);
    }

    @Operation(summary = "Get workout by id",
            description = "Returns workout details by id")
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponseDTO> getWorkoutById (
            @Parameter(description = "Workout ID")
            @PathVariable Long id
    ){
        WorkoutResponseDTO workout = workoutService.getWorkoutById(id);
        return ResponseEntity.ok(workout);
    }
}
