package com.example.fitnesstracker.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(exclude = "uploadedAt")
public class MediaResponseDTO {
    private Long id;
    private String fileName;
    private String url;
    private Long workoutId;
    private LocalDateTime uploadedAt;
}
