package com.example.fitnesstracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private String fileName;
    private String filePath;
    private String contentType;
    private Long size;
    private LocalDateTime uploadedAt;
    @ManyToOne
    @JoinColumn(name = "workout_id")
    private Workout workout;
}
