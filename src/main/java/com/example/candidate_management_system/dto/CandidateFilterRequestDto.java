
package com.example.candidate_management_system.dto;

import com.example.candidate_management_system.enums.NoticePeriod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

import java.math.BigDecimal;

@Schema(description = "Filter criteria for searching candidates")
public record CandidateFilterRequestDto(

        @Schema(description = "General keyword for candidate search", example = "Java")
        String keyword,

        @Schema(description = "Filter by technical skill", example = "Spring Boot")
        String skill,

        @Schema(description = "Minimum experience in years", example = "2.0")
        @DecimalMin("0.0")
        @DecimalMax("99.9")
        BigDecimal minExperience,

        @Schema(description = "Maximum experience in years", example = "5.0")
        @DecimalMin("0.0")
        @DecimalMax("99.9")
        BigDecimal maxExperience,

        @Schema(description = "Filter by notice period", example = "IMMEDIATE")
        NoticePeriod noticePeriod,

        @Schema(description = "Filter by candidate location", example = "Hyderabad")
        String location,

        @Schema(description = "Filter by current company", example = "Infosys")
        String currentCompany

) {}
