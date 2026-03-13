package com.example.fitnesstracker.dto;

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
    private String title;

    @NotBlank(message = "Type cannot be empty")
    private String type;

    @PastOrPresent(message = "Data must be in the past or today")
    private LocalDate date;

    @Min(value = 1, message = "Duration must be greater than 0")
    private Integer duration;

    @Min(value = 1, message = "Calories must be greater than 0")
    private Integer calories;
}
