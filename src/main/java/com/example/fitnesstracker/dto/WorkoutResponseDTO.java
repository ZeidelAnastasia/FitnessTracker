package com.example.fitnesstracker.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class WorkoutResponseDTO {
    private Long id;
    private String title;
    private String type;
    private LocalDate date;
    private Integer duration;
    private Integer calories;
}
