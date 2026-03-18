package com.example.fitnesstracker.specification;

import com.example.fitnesstracker.dto.WorkoutFilterDTO;
import com.example.fitnesstracker.entity.Workout;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class WorkoutSpecification {
    public static Specification<Workout> hasType(String type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Workout> dateAfter(LocalDate dateFrom) {
        return (root, query, cb) ->
                dateFrom == null ? null : cb.greaterThanOrEqualTo(root.get("date"), dateFrom);
    }

    public static Specification<Workout> dateBefore(LocalDate dateTo) {
        return (root, query, cb) ->
                dateTo == null ? null : cb.lessThanOrEqualTo(root.get("date"), dateTo);
    }

    public static Specification<Workout> durationGreater(Integer durationFrom) {
        return (root, query, cb) ->
                durationFrom == null ? null : cb.greaterThanOrEqualTo(root.get("duration"), durationFrom);
    }

    public static Specification<Workout> durationLess(Integer durationTo) {
        return (root, query, cb) ->
                durationTo == null ? null : cb.lessThanOrEqualTo(root.get("duration"), durationTo);
    }

    public static Specification<Workout> build(WorkoutFilterDTO filter) {

        return Specification
                .where(hasType(filter.getType()))
                .and(dateAfter(filter.getDateFrom()))
                .and(dateBefore(filter.getDateTo()))
                .and(durationGreater(filter.getDurationFrom()))
                .and(durationLess(filter.getDurationTo()));
    }
}
