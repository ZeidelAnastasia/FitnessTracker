package com.example.fitnesstracker.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MediaResponseDTO {
    private Long id;
    private String fileName;
    private String url;
    private Long workoutId;
    private LocalDateTime uploadedAt;
}
