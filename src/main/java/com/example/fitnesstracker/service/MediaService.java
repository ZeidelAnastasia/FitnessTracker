package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.entity.Media;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.MediaNotFoundException;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.repository.MediaRepository;
import com.example.fitnesstracker.repository.WorkoutRepository;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.validation.method.MethodValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {
    private final MediaRepository mediaRepository;
    private final WorkoutRepository workoutRepository;
    private final S3Service s3Service;
    private final String uploadDir = "uploads/";

    public MediaResponseDTO upload(Long workoutId, MultipartFile file) {

        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new WorkoutNotFoundException(workoutId));

        String fileName = s3Service.uploadFile(file);

        Media media = new Media();
        media.setFileName(fileName);
        media.setWorkout(workout);
        media.setUploadedAt(LocalDateTime.now());

        Media saved = mediaRepository.save(media);

        return new MediaResponseDTO(
                saved.getId(),
                saved.getFileName(),
                s3Service.getFileUrl(saved.getFileName()),
                workout.getId(),
                saved.getUploadedAt()
        );
    }

    public InputStream getFile(Long id) {

        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new MediaNotFoundException(id));

        return s3Service.getFile(media.getFileName());
    }

    public List<MediaResponseDTO> getWorkoutMedia(Long workoutId) {

        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new WorkoutNotFoundException(workoutId));

        return mediaRepository.findByWorkoutId(workoutId).stream()
                .map(media -> new MediaResponseDTO(
                        media.getId(),
                        media.getFileName(),
                        s3Service.getFileUrl(media.getFileName()),
                        workout.getId(),
                        media.getUploadedAt()
                ))
                .toList();
    }
}
