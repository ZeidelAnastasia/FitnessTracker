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
    private final String uploadDir = "uploads/";

    public MediaResponseDTO upload(Long workoutId, MultipartFile file) throws IOException {

        Workout workout = workoutRepository.findById(workoutId).orElseThrow(() -> new WorkoutNotFoundException(workoutId));

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path path = Paths.get(uploadDir + fileName);
        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());

        Media media = new Media();
        media.setFileName(fileName);
        media.setFilePath(path.toString());
        media.setContentType(file.getContentType());
        media.setSize(file.getSize());
        media.setUploadedAt(LocalDateTime.now());
        media.setWorkout(workout);

        Media saved = mediaRepository.save(media);

        return new MediaResponseDTO(
                saved.getId(),
                saved.getFileName(),
                "/media/" + saved.getId(),
                workoutId,
                saved.getUploadedAt()
        );
    }

    public Resource getFile(Long id) throws IOException{
        Media media = mediaRepository.findById(id).orElseThrow(() -> new MediaNotFoundException(id));

        Path path = Paths.get(media.getFilePath());

        return new UrlResource(path.toUri());
    }

    public List<MediaResponseDTO> getWorkoutMedia(Long workoutId){

        List<Media> mediaList = mediaRepository.findByWorkoutId(workoutId);

        return mediaList.stream()
                .map(media -> new MediaResponseDTO(
                        media.getId(),
                        media.getFileName(),
                        "/media/" + media.getId(),
                        media.getWorkout().getId(),
                        media.getUploadedAt()
                ))
                .toList();
    }
}
