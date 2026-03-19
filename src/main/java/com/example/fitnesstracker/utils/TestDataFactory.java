package com.example.fitnesstracker.utils;

import com.example.fitnesstracker.dto.*;
import com.example.fitnesstracker.entity.Media;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.entity.User;
import com.example.fitnesstracker.entity.Workout;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@UtilityClass
public class TestDataFactory {

    private static final String USERNAME = "user";
    private static final String PASSWORD = "123";
    private static final String ENCODED_PASSWORD = "encodedPassword";
    private static final String ACCESS_TOKEN = "access-token";
    private static final String REFRESH_TOKEN = "refresh-token";

    private static final Long MEDIA_ID = 1L;
    private static final String FILE_NAME = "test.jpg";
    private static final String MEDIA_URL = "/media/1";
    private static final Long WORKOUT_ID = 1L;
    private static final LocalDateTime UPLOAD_TIME = LocalDateTime.now();

    private static final String WORKOUT_TITLE = "Running";
    private static final String WORKOUT_TYPE = "Morning run";
    private static final Integer WORKOUT_DURATION = 30;
    private static final Integer WORKOUT_CALORIES = 300;
    private static final LocalDate WORKOUT_DATE = LocalDate.now();

    public RegisterRequestDTO registerRequest() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername(USERNAME);
        request.setPassword(PASSWORD);
        return request;
    }

    public LoginRequestDTO loginRequest() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername(USERNAME);
        request.setPassword(PASSWORD);
        return request;
    }

    public RefreshRequestDTO refreshRequest() {
        RefreshRequestDTO request = new RefreshRequestDTO();
        request.setRefreshToken(REFRESH_TOKEN);
        return request;
    }

    public User user() {
        User user = new User();
        user.setId(1L);
        user.setUsername(USERNAME);
        user.setPassword(ENCODED_PASSWORD);
        return user;
    }

    public RefreshToken refreshToken(User user) {
        RefreshToken token = new RefreshToken();
        token.setId(1L);
        token.setToken(REFRESH_TOKEN);
        token.setUser(user);
        token.setExpiryDate(Instant.now());
        return token;
    }

    public AuthResponseDTO authResponse() {
        return new AuthResponseDTO(ACCESS_TOKEN, REFRESH_TOKEN);
    }

    public MediaResponseDTO mediaResponseDTO() {
        return new MediaResponseDTO(
                MEDIA_ID,
                FILE_NAME,
                MEDIA_URL,
                WORKOUT_ID,
                UPLOAD_TIME
        );
    }

    public MediaResponseDTO mediaResponseDTO(Long id, String fileName, Long workoutId) {
        return new MediaResponseDTO(
                id,
                fileName,
                "/media/" + id,
                workoutId,
                UPLOAD_TIME
        );
    }

    public List<MediaResponseDTO> mediaResponseDTOList() {
        return List.of(
                mediaResponseDTO(1L, "photo1.jpg", 1L),
                mediaResponseDTO(2L, "photo2.jpg", 1L)
        );
    }

    public List<Media> mediaList() {
        return List.of(
                media(1L, "photo1.jpg", 1L),
                media(2L, "photo2.jpg", 1L)
        );
    }

    public MockMultipartFile mockMultipartFile() {
        return new MockMultipartFile(
                "file",
                FILE_NAME,
                "image/jpeg",
                "test image content".getBytes()
        );
    }

    public InputStream fileInputStream() {
        return InputStream.nullInputStream();
    }

    public Media media() {
        Media media = new Media();
        media.setId(MEDIA_ID);
        media.setFileName(FILE_NAME);
        media.setUploadedAt(LocalDateTime.now());

        Workout workout = new Workout();
        workout.setId(WORKOUT_ID);
        media.setWorkout(workout);

        return media;
    }

    public Media media(Long id, String fileName, Long workoutId) {
        Media media = new Media();
        media.setId(id);
        media.setFileName(fileName);
        media.setUploadedAt(LocalDateTime.now());

        Workout workout = new Workout();
        workout.setId(workoutId);
        media.setWorkout(workout);

        return media;
    }



    public Workout workout() {
        Workout workout = new Workout();
        workout.setId(WORKOUT_ID);
        workout.setTitle(WORKOUT_TITLE);
        workout.setType(WORKOUT_TYPE);
        workout.setDuration(WORKOUT_DURATION);
        workout.setCalories(WORKOUT_CALORIES);
        workout.setDate(WORKOUT_DATE);
        return workout;
    }

    public WorkoutRequestDTO workoutRequestDTO() {
        WorkoutRequestDTO request = new WorkoutRequestDTO();
        request.setTitle(WORKOUT_TITLE);
        request.setType(WORKOUT_TYPE);
        request.setDuration(WORKOUT_DURATION);
        request.setCalories(WORKOUT_CALORIES);
        request.setDate(WORKOUT_DATE);
        return request;
    }

    public WorkoutRequestDTO workoutRequestDTO(String title, String type, Integer duration, Integer calories) {
        WorkoutRequestDTO request = new WorkoutRequestDTO();
        request.setTitle(title);
        request.setType(type);
        request.setDuration(duration);
        request.setCalories(calories);
        request.setDate(WORKOUT_DATE);
        return request;
    }

    public WorkoutResponseDTO workoutResponseDTO() {
        WorkoutResponseDTO response = new WorkoutResponseDTO();
        response.setId(WORKOUT_ID);
        response.setTitle(WORKOUT_TITLE);
        response.setType(WORKOUT_TYPE);
        response.setDuration(WORKOUT_DURATION);
        response.setCalories(WORKOUT_CALORIES);
        response.setDate(WORKOUT_DATE);
        return response;
    }

    public WorkoutResponseDTO workoutResponseDTO(Long id, String title) {
        WorkoutResponseDTO response = new WorkoutResponseDTO();
        response.setId(id);
        response.setTitle(title);
        response.setType(WORKOUT_TYPE);
        response.setDuration(WORKOUT_DURATION);
        response.setCalories(WORKOUT_CALORIES);
        response.setDate(WORKOUT_DATE);
        return response;
    }

    public Page<WorkoutResponseDTO> workoutResponsePage() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("date").descending());
        return new PageImpl<>(
                List.of(workoutResponseDTO(1L, "Running")),
                pageable,
                1
        );
    }

    public Page<WorkoutResponseDTO> emptyWorkoutResponsePage() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("date").descending());
        return new PageImpl<>(List.of(), pageable, 0);
    }


    public WorkoutFilterDTO workoutFilterDTO(String type, Integer durationFrom, Integer durationTo) {
        WorkoutFilterDTO filter = new WorkoutFilterDTO();
        filter.setType(type);
        filter.setDurationFrom(durationFrom);
        filter.setDurationTo(durationTo);
        return filter;
    }
}