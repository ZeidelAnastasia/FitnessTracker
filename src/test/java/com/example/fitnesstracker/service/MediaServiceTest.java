package com.example.fitnesstracker.service;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.entity.Media;
import com.example.fitnesstracker.entity.Workout;
import com.example.fitnesstracker.exception.MediaNotFoundException;
import com.example.fitnesstracker.exception.WorkoutNotFoundException;
import com.example.fitnesstracker.repository.MediaRepository;
import com.example.fitnesstracker.repository.WorkoutRepository;
import com.example.fitnesstracker.utils.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private S3Service s3Service;

    @InjectMocks
    private MediaService mediaService;

    @Captor
    private ArgumentCaptor<Media> mediaCaptor;

    @Test
    void uploadTest() {
        Long workoutId = 1L;
        MockMultipartFile file = TestDataFactory.mockMultipartFile();
        Workout workout = TestDataFactory.workout();

        String generatedFileName = "generated_test.jpg";
        Media savedMedia = TestDataFactory.media(10L, generatedFileName, workoutId);

        MediaResponseDTO expectedResponse = TestDataFactory.mediaResponseDTO(
                10L,
                generatedFileName,
                workoutId
        );

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(s3Service.uploadFile(any(MultipartFile.class))).thenReturn(generatedFileName);
        when(mediaRepository.save(any(Media.class))).thenReturn(savedMedia);
        when(s3Service.getFileUrl(generatedFileName)).thenReturn(expectedResponse.getUrl());

        MediaResponseDTO actualResponse = mediaService.upload(workoutId, file);

        assertEquals(expectedResponse, actualResponse);

        verify(s3Service).uploadFile(file);
        verify(mediaRepository).save(mediaCaptor.capture());

        Media capturedMedia = mediaCaptor.getValue();
        assertEquals(generatedFileName, capturedMedia.getFileName());
        assertEquals(workout, capturedMedia.getWorkout());
        assertNotNull(capturedMedia.getUploadedAt());
    }

    @Test
    void uploadWorkoutNotFoundTest() {
        Long workoutId = 1L;
        MockMultipartFile file = TestDataFactory.mockMultipartFile();

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class,
                () -> mediaService.upload(workoutId, file));

        verify(s3Service, never()).uploadFile(any());
        verify(mediaRepository, never()).save(any());
    }

    @Test
    void getFileTest() {
        Long mediaId = 1L;
        Media media = TestDataFactory.media();
        InputStream expectedInputStream = TestDataFactory.fileInputStream();

        when(mediaRepository.findById(mediaId)).thenReturn(Optional.of(media));
        when(s3Service.getFile(media.getFileName())).thenReturn(expectedInputStream);

        InputStream actualInputStream = mediaService.getFile(mediaId);

        assertEquals(expectedInputStream, actualInputStream);

        verify(s3Service).getFile(media.getFileName());
    }

    @Test
    void getFileNotFoundTest() {
        Long mediaId = 1L;

        when(mediaRepository.findById(mediaId)).thenReturn(Optional.empty());

        assertThrows(MediaNotFoundException.class,
                () -> mediaService.getFile(mediaId));

        verify(s3Service, never()).getFile(any());
    }

    @Test
    void getWorkoutMediaTest() {
        Long workoutId = 1L;
        Workout workout = TestDataFactory.workout();
        List<Media> mediaList = TestDataFactory.mediaList();

        MediaResponseDTO expected1 = TestDataFactory.mediaResponseDTO(1L, "photo1.jpg", 1L);
        MediaResponseDTO expected2 = TestDataFactory.mediaResponseDTO(2L, "photo2.jpg", 1L);
        List<MediaResponseDTO> expectedList = List.of(expected1, expected2);

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(mediaRepository.findByWorkoutId(workoutId)).thenReturn(mediaList);
        when(s3Service.getFileUrl("photo1.jpg")).thenReturn(expected1.getUrl());
        when(s3Service.getFileUrl("photo2.jpg")).thenReturn(expected2.getUrl());

        List<MediaResponseDTO> actualList = mediaService.getWorkoutMedia(workoutId);

        assertEquals(expectedList, actualList);

    }

    @Test
    void getWorkoutMediaWorkoutNotFoundTest() {
        Long workoutId = 1L;

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.empty());

        assertThrows(WorkoutNotFoundException.class,
                () -> mediaService.getWorkoutMedia(workoutId));

        verify(mediaRepository, never()).findByWorkoutId(any());
        verify(s3Service, never()).getFileUrl(any());
    }

    @Test
    void getWorkoutMediaEmptyListTest() {
        Long workoutId = 1L;
        Workout workout = TestDataFactory.workout();
        List<Media> emptyMediaList = List.of();
        List<MediaResponseDTO> expectedList = List.of();

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(mediaRepository.findByWorkoutId(workoutId)).thenReturn(emptyMediaList);

        List<MediaResponseDTO> actualList = mediaService.getWorkoutMedia(workoutId);

        assertEquals(expectedList, actualList);

        verify(s3Service, never()).getFileUrl(any());
    }

    @Test
    void uploadWithS3ExceptionTest() {
        Long workoutId = 1L;
        MockMultipartFile file = TestDataFactory.mockMultipartFile();
        Workout workout = TestDataFactory.workout();

        when(workoutRepository.findById(workoutId)).thenReturn(Optional.of(workout));
        when(s3Service.uploadFile(any(MultipartFile.class)))
                .thenThrow(new RuntimeException("S3 upload failed"));

        assertThrows(RuntimeException.class,
                () -> mediaService.upload(workoutId, file));

        verify(mediaRepository, never()).save(any());
    }
}
