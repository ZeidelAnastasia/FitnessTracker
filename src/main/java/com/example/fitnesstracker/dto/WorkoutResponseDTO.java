package com.example.fitnesstracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutResponseDTO {
    private Long id;
    private String title;
    private String type;
    private LocalDate date;
    private Integer duration;
    private Integer calories;
}
