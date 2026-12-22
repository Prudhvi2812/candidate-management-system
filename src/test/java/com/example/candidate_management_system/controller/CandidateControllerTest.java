        package com.example.candidate_management_system.controller;

import com.example.candidate_management_system.dto.CandidateFilterRequestDto;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.enums.NoticePeriod;
import com.example.candidate_management_system.service.CandidateService;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CandidateService candidateService;

    private CandidateRequestDto request;
    private CandidateResponseDto response;

    private final NoticePeriod noticePeriod = NoticePeriod.values()[0];

    @BeforeEach
    void setUp() {

        request = new CandidateRequestDto(
                "John",
                "john@gmail.com",
                "9876543210",
                new BigDecimal("3.5"),
                Set.of("Java", "Spring Boot"),
                noticePeriod,
                LocalDate.of(2026, 12, 31),
                "ABC Company",
                "Hyderabad"
        );

        response = new CandidateResponseDto(
                1L,
                "John",
                "john@gmail.com",
                "9876543210",
                new BigDecimal("3.5"),
                Set.of("Java", "Spring Boot"),
                noticePeriod,
                LocalDate.of(2026, 12, 31),
                "ABC Company",
                "Hyderabad"
        );
    }

    // 1. Create candidate

    @Test
    void createCandidate_shouldReturnCreatedResponse() throws Exception {

        when(candidateService.createCandidate(any(CandidateRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"));

        verify(candidateService).createCandidate(any(CandidateRequestDto.class));
    }

    // 2. Create candidate with invalid request

    @Test
    void createCandidate_shouldReturnBadRequestForInvalidInput() throws Exception {

        CandidateRequestDto invalidRequest = new CandidateRequestDto(
                "",
                "invalid-email",
                "123",
                new BigDecimal("-1"),
                Set.of(),
                noticePeriod,
                null,
                null,
                null
        );

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(candidateService);
    }

    // 3. Update candidate

    @Test
    void updateCandidate_shouldReturnUpdatedResponse() throws Exception {

        when(candidateService.updateCandidate(eq(1L), any(CandidateRequestDto.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/candidates/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"));

        verify(candidateService).updateCandidate(eq(1L), any(CandidateRequestDto.class));
    }

    // 4. Get all candidates with pagination

    @Test
    void getAllCandidates_shouldReturnPaginatedCandidates() throws Exception {

        PageRequest pageable = PageRequest.of(0, 10);

        when(candidateService.getAllCandidates(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(response), pageable, 1));

        mockMvc.perform(get("/api/candidates")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("John"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(candidateService).getAllCandidates(any(Pageable.class));
    }

    // 5. Get candidate by ID

    @Test
    void getCandidateById_shouldReturnCandidate() throws Exception {

        when(candidateService.getCandidateById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"));

        verify(candidateService).getCandidateById(1L);
    }

    // 6. Delete candidate

    @Test
    void deleteCandidate_shouldReturnNoContent() throws Exception {

        doNothing().when(candidateService).deleteCandidate(1L);

        mockMvc.perform(delete("/api/candidates/1"))
                .andExpect(status().isNoContent());

        verify(candidateService).deleteCandidate(1L);
    }

    // 7. Search candidates

    @Test
    void searchCandidates_shouldReturnSearchResults() throws Exception {

        PageRequest pageable = PageRequest.of(0, 10);

        when(candidateService.searchCandidates(eq("java"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(response), pageable, 1));

        mockMvc.perform(get("/api/candidates/search")
                        .param("keyword", "java")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("John"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(candidateService).searchCandidates(eq("java"), any(Pageable.class));
    }

    // 8. Filter candidates

    @Test
    void filterCandidates_shouldReturnFilteredResults() throws Exception {

        PageRequest pageable = PageRequest.of(0, 10);

        when(candidateService.filterCandidates(
                any(CandidateFilterRequestDto.class),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(response), pageable, 1));

        mockMvc.perform(get("/api/candidates/filter")
                        .param("keyword", "John")
                        .param("skill", "Java")
                        .param("minExperience", "2.0")
                        .param("maxExperience", "5.0")
                        .param("location", "Hyderabad")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("John"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(candidateService).filterCandidates(
                any(CandidateFilterRequestDto.class),
                any(Pageable.class)
        );
    }
}
