package com.example.fitnesstracker.repository;

import com.example.fitnesstracker.entity.Media;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByWorkoutId(Long workoutId);
}
