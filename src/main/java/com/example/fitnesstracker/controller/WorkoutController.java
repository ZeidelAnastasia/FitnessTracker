package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/workouts")
@Tag(name = "Workouts", description = "API for managing workouts")
@ApiResponses({
        @ApiResponse(
                responseCode = "400",
                description = "Validation error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Internal server error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
})
@AllArgsConstructor
public class WorkoutController {
    private final WorkoutService workoutService;

    @Operation(summary = "Create workout",
        description = "Creates a new workout")
    @ApiResponse(
            responseCode = "201",
            description = "Workout created",
            content = @Content(schema = @Schema(implementation = WorkoutResponseDTO.class))
    )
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
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Workout deleted"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Workout not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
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
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Workout updated",
                    content = @Content(schema = @Schema(implementation = WorkoutResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Workout not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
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
    @ApiResponse(
            responseCode = "200",
            description = "List of workouts returned"
    )
    @GetMapping
    public ResponseEntity<Page<WorkoutResponseDTO>> getAllWorkouts (
            @Parameter(description = "Workout type filter")
            @RequestParam(required = false)
            String type,

            @Parameter(description = "Workout data after filter")
            @RequestParam(required = false)
            LocalDate dateFrom,

            @Parameter(description = "Workout data before filter")
            @RequestParam(required = false)
            LocalDate dateTo,

            @Parameter(description = "Workout duration greater filter")
            @RequestParam(required = false)
            Integer durationFrom,

            @Parameter(description = "Workout duration less filter")
            @RequestParam(required = false)
            Integer durationTo,

            Pageable pageable
    ){
        Page<WorkoutResponseDTO> workouts = workoutService.getAllWorkouts(
                type, dateFrom, dateTo, durationFrom, durationTo, pageable);
        return ResponseEntity.ok(workouts);
    }

    @Operation(summary = "Get workout by id",
            description = "Returns workout details by id")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Workout found",
                    content = @Content(schema = @Schema(implementation = WorkoutResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Workout not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponseDTO> getWorkoutById (
            @Parameter(description = "Workout ID")
            @PathVariable Long id
    ){
        WorkoutResponseDTO workout = workoutService.getWorkoutById(id);
        return ResponseEntity.ok(workout);
    }
}
