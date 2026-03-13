package com.example.fitnesstracker.repository;

import com.example.fitnesstracker.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkoutRepository extends
        JpaRepository<Workout, Long>,
        JpaSpecificationExecutor<Workout> {
}
