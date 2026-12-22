package com.example.candidate_management_system.service;

import com.example.candidate_management_system.dto.CandidateFilterRequestDto;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CandidateService {
    CandidateResponseDto createCandidate(CandidateRequestDto request);

    CandidateResponseDto updateCandidate(Long id, CandidateRequestDto request);

    CandidateResponseDto getCandidateById(Long id);

    Page<CandidateResponseDto> getAllCandidates(Pageable pageable);

    void deleteCandidate(Long id);

    Page<CandidateResponseDto> searchCandidates(
            String keyword, Pageable pageable);

    Page<CandidateResponseDto> filterCandidates(
            CandidateFilterRequestDto filterRequest,
            Pageable pageable
    );


}
