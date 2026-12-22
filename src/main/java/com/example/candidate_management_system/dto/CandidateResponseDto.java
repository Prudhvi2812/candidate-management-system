
package com.example.candidate_management_system.dto;

import com.example.candidate_management_system.enums.NoticePeriod;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Response object containing candidate details")
public record CandidateResponseDto(

        @Schema(description = "Unique candidate ID", example = "101")
        Long id,

        @Schema(description = "Candidate's full name", example = "Rahul Kumar")
        String name,

        @Schema(description = "Candidate's email address", example = "rahul@gmail.com")
        String email,

        @Schema(description = "Candidate's contact number", example = "+919876543210")
        String phone,

        @Schema(description = "Professional experience in years", example = "2.5")
        BigDecimal experience,

        @Schema(description = "Candidate's technical skills", example = "[\"Java\", \"Spring Boot\", \"PostgreSQL\"]")
        Set<String> skills,

        @Schema(description = "Candidate's notice period", example = "IMMEDIATE")
        NoticePeriod noticePeriod,

        @Schema(description = "Last working date", example = "2026-12-31")
        LocalDate lwd,

        @Schema(description = "Current company", example = "Infosys")
        String currentCompany,

        @Schema(description = "Current location", example = "Hyderabad")
        String currentLocation

) {
}
