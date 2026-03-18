package com.example.fitnesstracker.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WorkoutFilterDTO {

    private String type;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Integer durationFrom;
    private Integer durationTo;
}
