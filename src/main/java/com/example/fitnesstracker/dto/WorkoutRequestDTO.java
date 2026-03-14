package com.example.fitnesstracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WorkoutRequestDTO {
    @NotBlank(message = "Title cannot be empty")
    @Size(max = 100, message = "Title length must be <= 100")
    @Schema(example = "Morning Run")
    private String title;

    @NotBlank(message = "Type cannot be empty")
    @Schema(example = "Cardio")
    private String type;

    @PastOrPresent(message = "Data must be in the past or today")
    @Schema(example = "2026-03-03")
    private LocalDate date;

    @Min(value = 1, message = "Duration must be greater than 0")
    @Schema(example = "30")
    private Integer duration;

    @Min(value = 1, message = "Calories must be greater than 0")
    @Schema(example = "300")
    private Integer calories;
}
