package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.service.MediaService;
import com.example.fitnesstracker.swagger.MediaApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/media")
@RequiredArgsConstructor
public class MediaController implements MediaApi {

    private final MediaService mediaService;

    @Override
    @PostMapping(value = "/{workoutId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponseDTO> uploadImage(
            @PathVariable Long workoutId,
            @RequestParam("file") MultipartFile file
    ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mediaService.upload(workoutId, file));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Resource> getImage(@PathVariable Long id){

        InputStream stream = mediaService.getFile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(new InputStreamResource(stream));
    }

    @Override
    @GetMapping("/{id}/media")
    public ResponseEntity<List<MediaResponseDTO>> getWorkoutMedia(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(mediaService.getWorkoutMedia(id));
    }
}
