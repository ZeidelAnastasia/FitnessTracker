package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.entity.Media;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.MediaNotFoundException;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.repository.MediaRepository;
import com.example.fitnesstracker.repository.WorkoutRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private WorkoutRepository workoutRepository;

    @InjectMocks
    private MediaService mediaService;

    @Test
    void uploadTest() throws Exception{

        Workout workout = new Workout();
        workout.setId(1L);

        MultipartFile file = new MockMultipartFile(
                "file",
                "photo.jpg",
                "image/jpeg",
                "test-data".getBytes()
        );

        Media savedMedia = new Media();
        savedMedia.setId(10L);
        savedMedia.setFileName("generated_photo.jpg");
        savedMedia.setFilePath("uploads/generated_photo.jpg");
        savedMedia.setContentType("image/jpeg");
        savedMedia.setSize(file.getSize());
        savedMedia.setUploadedAt(LocalDateTime.now());
        savedMedia.setWorkout(workout);

        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout));
        when(mediaRepository.save(any(Media.class))).thenReturn(savedMedia);

        MediaResponseDTO response = mediaService.upload(1L, file);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(1L, response.getWorkoutId());

        verify(mediaRepository).save(any(Media.class));
    }

    @Test
    void uploadExceptionTest(){

        MultipartFile file = new MockMultipartFile(
                "file",
                "photo.jpg",
                "image/jpeg",
                "data".getBytes()
        );

        when(workoutRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class,
                () -> mediaService.upload(1L, file));
    }

    @Test
    void getFileTest() throws Exception {

        Path tempFile = Files.createTempFile("test", ".jpg");

        Media media = new Media();
        media.setId(1L);
        media.setFilePath(tempFile.toString());

        when(mediaRepository.findById(1L)).thenReturn(Optional.of(media));

        Resource resource = mediaService.getFile(1L);

        assertNotNull(resource);
        assertTrue(resource.exists());
    }

    @Test
    void getFileExceptionTest(){
        when(mediaRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(MediaNotFoundException.class,
                () -> mediaService.getFile(1L));
    }

    @Test
    void getWorkoutMediaTest(){

        Workout workout = new Workout();
        workout.setId(1L);

        Media media = new Media();
        media.setId(10L);
        media.setFileName("photo.jpg");
        media.setWorkout(workout);
        media.setUploadedAt(LocalDateTime.now());

        when(mediaRepository.findByWorkoutId(1L)).thenReturn(List.of(media));

        List<MediaResponseDTO> result = mediaService.getWorkoutMedia(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals(1L, result.get(0).getWorkoutId());
    }

    @Test
    void getWorkoutMediaExceptionTest(){

        when(mediaRepository.findByWorkoutId(1L)).thenReturn(List.of());

        List<MediaResponseDTO> result = mediaService.getWorkoutMedia(1L);

        assertTrue(result.isEmpty());
    }
}
