package com.example.fitnesstracker.swagger;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

@SecurityRequirement(name = "bearerAuth")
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
public interface WorkoutApi {

    @Operation(summary = "Create workout", description = "Creates a new workout")
    @ApiResponse(
            responseCode = "201",
            description = "Workout created",
            content = @Content(schema = @Schema(implementation = WorkoutResponseDTO.class))
    )
    ResponseEntity<WorkoutResponseDTO> createWorkout(WorkoutRequestDTO workoutRequestDTO);


    @Operation(summary = "Delete workout", description = "Deletes workout by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Workout deleted"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Workout not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    ResponseEntity<Void> deleteWorkout(@Parameter(description = "Workout ID") Long id);


    @Operation(summary = "Update workout", description = "Updates existing workout")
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
    ResponseEntity<WorkoutResponseDTO> updateWorkout(@Parameter(description = "Workout ID") Long id, WorkoutRequestDTO workoutRequestDTO);


    @Operation(summary = "Get all workouts", description = "Returns paginated list of workouts")
    @ApiResponse(responseCode = "200", description = "List of workouts returned")
    ResponseEntity<Page<WorkoutResponseDTO>> getAllWorkouts(
            WorkoutFilterDTO filter,
            Pageable pageable
    );


    @Operation(summary = "Get workout by id", description = "Returns workout details by id")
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
    ResponseEntity<WorkoutResponseDTO> getWorkoutById(@Parameter(description = "Workout ID") Long id);
}
