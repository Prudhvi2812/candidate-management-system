
package com.example.candidate_management_system.dto;

import com.example.candidate_management_system.enums.NoticePeriod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Request object containing candidate information")
public record CandidateRequestDto(

        @Schema(description = "Candidate's full name", example = "Rahul Kumar")
        @NotBlank(message = "Candidate name is required")
        @Size(max = 100)
        String name,

        @Schema(description = "Candidate's email address", example = "rahul@gmail.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 150)
        String email,

        @Schema(description = "Candidate's contact number", example = "+919876543210")
        @Pattern(
                regexp = "^\\+?[0-9]{10,14}$",
                message = "Invalid phone number"
        )
        String phone,

        @Schema(description = "Total professional experience in years", example = "2.5")
        @NotNull(message = "Experience is required")
        @DecimalMin(value = "0.0", message = "Experience cannot be negative")
        @Digits(integer = 2, fraction = 1)
        BigDecimal experience,

        @Schema(description = "Technical skills of the candidate", example = "[\"Java\", \"Spring Boot\", \"PostgreSQL\"]")
        @NotEmpty(message = "At least one skill is required")
        Set<@NotBlank(message = "Skill cannot be blank") String> skills,

        @Schema(description = "Candidate's notice period", example = "IMMEDIATE")
        @NotNull(message = "Notice period is required")
        NoticePeriod noticePeriod,

        @Schema(description = "Last working date, if applicable", example = "2026-12-31")
        LocalDate lwd,

        @Schema(description = "Candidate's current company", example = "Infosys")
        @Size(max = 150)
        String currentCompany,

        @Schema(description = "Candidate's current location", example = "Hyderabad")
        @Size(max = 100)
        String currentLocation

) {
}
