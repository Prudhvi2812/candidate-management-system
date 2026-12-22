
package com.example.candidate_management_system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Standard API error response")
public record ErrorResponseDto(

        @Schema(description = "Time when the error occurred", example = "2026-12-21T15:30:00")
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "HTTP error description", example = "Not Found")
        String error,

        @Schema(description = "Detailed error message", example = "Candidate not found with ID: 101")
        String message,

        @Schema(description = "API endpoint where the error occurred", example = "/api/candidates/101")
        String path

) {
}
