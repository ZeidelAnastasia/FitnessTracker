package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.dto.WorkoutRequestDTO;
import com.example.fitnesstracker.dto.WorkoutResponseDTO;
import com.example.fitnesstracker.service.WorkoutService;
import com.example.fitnesstracker.swagger.WorkoutApi;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/workouts")
@RequiredArgsConstructor
public class WorkoutController implements WorkoutApi {
    private final WorkoutService workoutService;

    @Override
    @PostMapping
    public ResponseEntity<WorkoutResponseDTO> createWorkout(
            @Valid @RequestBody WorkoutRequestDTO workoutRequestDTO
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutService.createWorkout(workoutRequestDTO));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkout(@PathVariable Long id) {
        workoutService.deleteWorkout(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutResponseDTO> updateWorkout(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutRequestDTO workoutRequestDTO
    ) {
        return ResponseEntity.ok(workoutService.updateWorkout(id, workoutRequestDTO));
    }

    @Override
    @PostMapping("/search")
    public ResponseEntity<Page<WorkoutResponseDTO>> getAllWorkouts(

            @RequestBody(required = false) WorkoutFilterDTO filter,

            @PageableDefault(
                    size = 10,
                    sort = "date",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {

        if (filter == null)
            filter = new WorkoutFilterDTO();

        return ResponseEntity.ok(
                workoutService.getAllWorkouts(filter, pageable)
        );
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutResponseDTO> getWorkoutById(@PathVariable Long id) {
        return ResponseEntity.ok(workoutService.getWorkoutById(id));
    }
}
