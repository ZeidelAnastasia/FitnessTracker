package com.example.fitnesstracker.controller;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import com.example.fitnesstracker.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/media")
@RequiredArgsConstructor
@Tag(name = "Media", description = "Upload photo")
public class MediaController {
    private final MediaService mediaService;

    @Operation(summary = "Upload media file",
        description = "Upload media file")
    @ApiResponses(value = {

            @ApiResponse(responseCode = "201", description = "Image uploaded",
                    content = @Content(schema = @Schema(implementation = MediaResponseDTO.class))),

            @ApiResponse(responseCode = "404", description = "Workout not found"),

            @ApiResponse(responseCode = "400", description = "Invalid file"),

            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(value = "/{workoutId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponseDTO> uploadImage(
            @PathVariable Long workoutId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        MediaResponseDTO response = mediaService.upload(workoutId, file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get image",
        description = "Get image")
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Image returned"),

            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long workoutId
    ) throws IOException {

        Resource file = mediaService.getFile(workoutId);

        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(file);
    }

    @Operation(summary = "Get all photos of workout")
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Photos returned"),
            @ApiResponse(responseCode = "404", description = "Workout not found")
    })
    @GetMapping("/{id}/media")
    public ResponseEntity<List<MediaResponseDTO>> getWorkoutMedia(
            @Parameter(description = "Workout ID")
            @PathVariable Long id
    ){
        List<MediaResponseDTO> media = mediaService.getWorkoutMedia(id);

        return ResponseEntity.ok(media);
    }
}
