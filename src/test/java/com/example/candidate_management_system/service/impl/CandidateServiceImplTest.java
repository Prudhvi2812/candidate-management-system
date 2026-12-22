        package com.example.candidate_management_system.service.impl;

import com.example.candidate_management_system.dto.CandidateFilterRequestDto;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.entity.Candidate;
import com.example.candidate_management_system.enums.NoticePeriod;
import com.example.candidate_management_system.exception.CandidateNotFoundException;
import com.example.candidate_management_system.exception.EmailAlreadyExistsException;
import com.example.candidate_management_system.mapper.CandidateMapper;
import com.example.candidate_management_system.repository.CandidateRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceImplTest {

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private CandidateMapper candidateMapper;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private Candidate candidate;
    private CandidateRequestDto request;
    private CandidateResponseDto response;

    @BeforeEach
    void setUp() {

        candidate = new Candidate();

        candidate.setId(1L);
        candidate.setName("Prudhvi Kumar");
        candidate.setEmail("rahul@gmail.com");
        candidate.setPhone("9876543210");
        candidate.setExperience(new BigDecimal("2.10"));
        candidate.setSkills(Set.of("Java", "Spring Boot"));
        candidate.setNoticePeriod(NoticePeriod.IMMEDIATE_JOINER);
        candidate.setLwd(null);
        candidate.setCurrentCompany("GlobalLogic India");
        candidate.setCurrentLocation("Hyderabad");

        request = new CandidateRequestDto(
                "Prudhvi Kumar",
                "rahul@gmail.com",
                "9876543210",
                new BigDecimal("2.10"),
                Set.of("Java", "Spring Boot"),
                NoticePeriod.IMMEDIATE_JOINER,
                null,
                "GlobalLogic India",
                "Hyderabad"
        );

        response = new CandidateResponseDto(
                1L,
                "Prudhvi Kumar",
                "rahul@gmail.com",
                "9876543210",
                new BigDecimal("2.10"),
                Set.of("Java", "Spring Boot"),
                NoticePeriod.IMMEDIATE_JOINER,
                null,
                "GlobalLogic India",
                "Hyderabad"
        );
    }

    // CREATE CANDIDATE

    @Test
    void createCandidate_shouldReturnCandidateResponse() {

        when(candidateRepository.existsByEmail(request.email()))
                .thenReturn(false);

        when(candidateMapper.toEntity(request))
                .thenReturn(candidate);

        when(candidateRepository.save(candidate))
                .thenReturn(candidate);

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        CandidateResponseDto result =
                candidateService.createCandidate(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Prudhvi Kumar", result.name());

        verify(candidateRepository).existsByEmail(request.email());
        verify(candidateRepository).save(candidate);
        verify(candidateMapper).toResponseDto(candidate);
    }

    @Test
    void createCandidate_shouldThrowExceptionWhenEmailExists() {

        when(candidateRepository.existsByEmail(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> candidateService.createCandidate(request)
        );

        verify(candidateRepository, never()).save(any());
        verify(candidateMapper, never()).toEntity(any());
    }

    // UPDATE CANDIDATE

    @Test
    void updateCandidate_shouldReturnUpdatedCandidate() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.save(candidate))
                .thenReturn(candidate);

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        CandidateResponseDto result =
                candidateService.updateCandidate(1L, request);

        assertNotNull(result);
        assertEquals(1L, result.id());

        verify(candidateRepository).findById(1L);
        verify(candidateMapper).updateEntity(request, candidate);
        verify(candidateRepository).save(candidate);
    }

    @Test
    void updateCandidate_shouldThrowExceptionWhenCandidateNotFound() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.updateCandidate(1L, request)
        );

        verify(candidateRepository, never()).save(any());
    }

    @Test
    void updateCandidate_shouldThrowExceptionWhenEmailAlreadyExists() {

        CandidateRequestDto updatedRequest = new CandidateRequestDto(
                "Prudhvi Kumar",
                "another@gmail.com",
                "9876543210",
                new BigDecimal("2.10"),
                Set.of("Java", "Spring Boot"),
                NoticePeriod.IMMEDIATE_JOINER,
                null,
                "GlobalLogic India",
                "Hyderabad"
        );

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.existsByEmail("another@gmail.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> candidateService.updateCandidate(1L, updatedRequest)
        );

        verify(candidateRepository, never()).save(any());
    }

    // GET CANDIDATE BY ID

    @Test
    void getCandidateById_shouldReturnCandidate() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        CandidateResponseDto result =
                candidateService.getCandidateById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Prudhvi Kumar", result.name());

        verify(candidateRepository).findById(1L);
        verify(candidateMapper).toResponseDto(candidate);
    }

    @Test
    void getCandidateById_shouldThrowExceptionWhenNotFound() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.getCandidateById(1L)
        );

        verify(candidateMapper, never()).toResponseDto(any());
    }

    // GET ALL CANDIDATES WITH PAGINATION

    @Test
    void getAllCandidates_shouldReturnPaginatedCandidates() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate), pageable, 1);

        when(candidateRepository.findAll(pageable))
                .thenReturn(candidatePage);

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        Page<CandidateResponseDto> result =
                candidateService.getAllCandidates(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Prudhvi Kumar", result.getContent().get(0).name());

        verify(candidateRepository).findAll(pageable);
        verify(candidateMapper).toResponseDto(candidate);
    }

    // SEARCH CANDIDATES

    @Test
    void searchCandidates_shouldReturnPaginatedResults() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate), pageable, 1);

        when(candidateRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                eq(pageable)
        )).thenReturn(candidatePage);

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        Page<CandidateResponseDto> result =
                candidateService.searchCandidates("Java", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Prudhvi Kumar", result.getContent().get(0).name());

        verify(candidateRepository).findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                eq(pageable)
        );
    }

    // FILTER CANDIDATES

    @Test
    void filterCandidates_shouldReturnPaginatedResults() {

        Pageable pageable = PageRequest.of(0, 10);

        CandidateFilterRequestDto filterRequest =
                new CandidateFilterRequestDto(
                        null,
                        "Java",
                        new BigDecimal("2.0"),
                        new BigDecimal("5.0"),
                        NoticePeriod.IMMEDIATE_JOINER,
                        "Hyderabad",
                        "GlobalLogic India"
                );

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate), pageable, 1);

        when(candidateRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                eq(pageable)
        )).thenReturn(candidatePage);

        when(candidateMapper.toResponseDto(candidate))
                .thenReturn(response);

        Page<CandidateResponseDto> result =
                candidateService.filterCandidates(filterRequest, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        verify(candidateRepository).findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                eq(pageable)
        );
    }

    // DELETE CANDIDATE

    @Test
    void deleteCandidate_shouldDeleteCandidateSuccessfully() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        assertDoesNotThrow(
                () -> candidateService.deleteCandidate(1L)
        );

        verify(candidateRepository).findById(1L);
        verify(candidateRepository).delete(candidate);
    }

    @Test
    void deleteCandidate_shouldThrowExceptionWhenNotFound() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.deleteCandidate(1L)
        );

        verify(candidateRepository, never()).delete(any(Candidate.class));
    }
}
