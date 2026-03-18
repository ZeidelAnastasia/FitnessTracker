package com.example.fitnesstracker.swagger;

import com.example.fitnesstracker.dto.MediaResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "Media", description = "Upload photo")
public interface MediaApi {

    @Operation(summary = "Upload media file", description = "Upload media file")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Image uploaded",
                    content = @Content(schema = @Schema(implementation = MediaResponseDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Workout not found"),
            @ApiResponse(responseCode = "400", description = "Invalid file"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    ResponseEntity<MediaResponseDTO> uploadImage(Long workoutId, MultipartFile file) throws IOException;


    @Operation(summary = "Get image", description = "Get image")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image returned"),
            @ApiResponse(responseCode = "404", description = "Media not found")
    })
    ResponseEntity<Resource> getImage(Long id) throws IOException;


    @Operation(summary = "Get all photos of workout")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Photos returned"),
            @ApiResponse(responseCode = "404", description = "Workout not found")
    })
    ResponseEntity<List<MediaResponseDTO>> getWorkoutMedia(@Parameter(description = "Workout ID") Long id);
}
