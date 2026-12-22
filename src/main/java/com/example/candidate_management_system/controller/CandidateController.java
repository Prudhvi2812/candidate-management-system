
package com.example.candidate_management_system.controller;

import com.example.candidate_management_system.dto.CandidateFilterRequestDto;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.service.CandidateService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Tag(
        name = "Candidate Management",
        description = "APIs for creating, updating, searching, filtering and managing candidates"
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    // Create candidate
    @PostMapping
    @Operation(
            summary = "Create a new candidate",
            description = "Registers a new candidate with personal details, experience and skills"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Candidate created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid candidate details"),
            @ApiResponse(responseCode = "409", description = "Candidate already exists")
    })
    public ResponseEntity<CandidateResponseDto> createCandidate(
            @RequestBody @Valid CandidateRequestDto request) {

        CandidateResponseDto response =
                candidateService.createCandidate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update candidate
    @PutMapping("/{candidateId}")
    @Operation(
            summary = "Update candidate",
            description = "Updates an existing candidate using the candidate ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Candidate updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid candidate details"),
            @ApiResponse(responseCode = "404", description = "Candidate not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<CandidateResponseDto> updateCandidate(
            @PathVariable Long candidateId,
            @RequestBody @Valid CandidateRequestDto request) {

        CandidateResponseDto response =
                candidateService.updateCandidate(candidateId, request);

        return ResponseEntity.ok(response);
    }

    // Get all candidates
    @GetMapping
    @Operation(
            summary = "Get all candidates",
            description = "Retrieves candidates with pagination and sorting"
    )
    public ResponseEntity<Page<CandidateResponseDto>> getAllCandidates(
            @ParameterObject
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        Page<CandidateResponseDto> candidates =
                candidateService.getAllCandidates(pageable);

        return ResponseEntity.ok(candidates);
    }

    // Get candidate by ID
    @GetMapping("/{candidateId}")
    @Operation(
            summary = "Get candidate by ID",
            description = "Retrieves candidate details using a unique candidate ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Candidate retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Candidate not found")
    })
    public ResponseEntity<CandidateResponseDto> getCandidateById(
            @PathVariable Long candidateId) {

        CandidateResponseDto response =
                candidateService.getCandidateById(candidateId);

        return ResponseEntity.ok(response);
    }

    // Delete candidate
    @DeleteMapping("/{candidateId}")
    @Operation(
            summary = "Delete candidate",
            description = "Permanently deletes a candidate using their ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Candidate deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Candidate not found")
    })
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable Long candidateId) {

        candidateService.deleteCandidate(candidateId);

        return ResponseEntity.noContent().build();
    }

    // Search candidates
    @GetMapping("/search")
    @Operation(
            summary = "Search candidates",
            description = "Searches candidates by name, email or skills with pagination"
    )
    public ResponseEntity<Page<CandidateResponseDto>> searchCandidates(
            @RequestParam String keyword,
            @ParameterObject
            @PageableDefault(size = 10, sort = "id",
                    direction = Sort.Direction.ASC) Pageable pageable) {

        Page<CandidateResponseDto> candidates =
                candidateService.searchCandidates(keyword, pageable);

        return ResponseEntity.ok(candidates);
    }

    // Filter candidates
    @GetMapping("/filter")
    @Operation(
            summary = "Filter candidates",
            description = "Filters candidates with pagination and sorting"
    )
    public ResponseEntity<Page<CandidateResponseDto>> filterCandidates(
            @Valid @ModelAttribute CandidateFilterRequestDto filterRequest,
            @ParameterObject
            @PageableDefault(size = 10, sort = "id",
                    direction = Sort.Direction.ASC) Pageable pageable) {

        Page<CandidateResponseDto> candidates =
                candidateService.filterCandidates(filterRequest, pageable);

        return ResponseEntity.ok(candidates);
    }
}
