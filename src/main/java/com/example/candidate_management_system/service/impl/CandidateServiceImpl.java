package com.example.candidate_management_system.service.impl;

import com.example.candidate_management_system.constants.AppConstants;
import com.example.candidate_management_system.dto.CandidateFilterRequestDto;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.entity.Candidate;
import com.example.candidate_management_system.exception.CandidateNotFoundException;
import com.example.candidate_management_system.exception.EmailAlreadyExistsException;
import com.example.candidate_management_system.exception.PhoneAlreadyExistsException;
import com.example.candidate_management_system.mapper.CandidateMapper;
import com.example.candidate_management_system.repository.CandidateRepository;
import com.example.candidate_management_system.service.CandidateService;
import com.example.candidate_management_system.specification.CandidateSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {
    private final CandidateRepository candidateRepository;
    private final CandidateMapper candidateMapper;


    @Override
    @Transactional
    public CandidateResponseDto createCandidate(CandidateRequestDto request) {

        log.info("Candidate creation started");

        if (candidateRepository.existsByEmail(request.email())) {
            log.warn("Candidate creation failed: Email already exists");
            throw new EmailAlreadyExistsException(
                    AppConstants.EMAIL_ALREADY_EXISTS
            );
        }

        if (request.phone() != null &&
                candidateRepository.existsByPhone(request.phone())) {

            throw new PhoneAlreadyExistsException(
                    "Phone number already exists"
            );
        }

        Candidate candidate = candidateMapper.toEntity(request);
        Candidate savedCandidate = candidateRepository.save(candidate);

        log.info("Candidate created successfully with ID: {}",
                savedCandidate.getId());

        return candidateMapper.toResponseDto(savedCandidate);
    }


    @Transactional
    @Override
    public CandidateResponseDto updateCandidate(
            Long id,
            CandidateRequestDto request) {

        log.info("Candidate update started for ID: {}", id);

        // 1. Find existing candidate
        Candidate existingCandidate = candidateRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Candidate not found with ID: {}", id);

                    return new CandidateNotFoundException(
                            "Candidate not found with ID: " + id
                    );
                });

        // 2. Check duplicate email only if email is changed
        if (!existingCandidate.getEmail().equalsIgnoreCase(request.email())
                && candidateRepository.existsByEmail(request.email())) {

            log.warn("Candidate update failed. Email already exists: {}",
                    request.email());

            throw new EmailAlreadyExistsException(
                    AppConstants.EMAIL_ALREADY_EXISTS
            );
        }

        if (request.phone() != null &&
                !request.phone().equals(existingCandidate.getPhone()) &&
                candidateRepository.existsByPhone(request.phone())) {

            throw new PhoneAlreadyExistsException(
                    "Phone number already exists"
            );
        }

        // 3. Update existing candidate using MapStruct
        candidateMapper.updateEntity(request, existingCandidate);

        // 4. Save updated candidate
        Candidate updatedCandidate =
                candidateRepository.save(existingCandidate);

        // 5. Convert entity to response DTO
        CandidateResponseDto response =
                candidateMapper.toResponseDto(updatedCandidate);

        log.info("Candidate updated successfully with ID: {}", id);

        return response;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponseDto> getAllCandidates(Pageable pageable) {

        log.info("Fetching candidates with pagination: {}", pageable);

        Page<CandidateResponseDto> response = candidateRepository
                .findAll(pageable)
                .map(candidateMapper::toResponseDto);

        log.info("Successfully fetched {} candidates",
                response.getNumberOfElements());

        return response;
    }
    @Override
    @Transactional
    public void deleteCandidate(Long id) {

        log.info("Candidate deletion started for ID: {}", id);

        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Candidate not found with ID: {}", id);

                    return new CandidateNotFoundException(
                            "Candidate not found with ID: " + id
                    );
                });

        candidateRepository.delete(candidate);

        log.info("Candidate deleted successfully with ID: {}", id);
    }


    @Override
    @Transactional(readOnly = true)
    public CandidateResponseDto getCandidateById(Long id) {

        log.info("Fetching candidate with ID: {}", id);

        // 1. Find candidate by ID
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Candidate not found with ID: {}", id);

                    return new CandidateNotFoundException(
                            "Candidate not found with ID: " + id
                    );
                });

        // 2. Convert entity to response DTO
        CandidateResponseDto response =
                candidateMapper.toResponseDto(candidate);

        log.info("Candidate fetched successfully with ID: {}", id);

        return response;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponseDto> searchCandidates(
            String keyword,
            Pageable pageable) {

        log.info("Searching candidates with keyword: {}", keyword);

        var specification = CandidateSpecification.search(keyword);

        Page<CandidateResponseDto> response = candidateRepository
                .findAll(specification, pageable)
                .map(candidateMapper::toResponseDto);

        log.info("Candidate search completed. Found {} candidates",
                response.getTotalElements());

        return response;
    }
    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponseDto> filterCandidates(
            CandidateFilterRequestDto filterRequest,
            Pageable pageable) {

        log.info("Filtering candidates with provided criteria");

        var specification =
                CandidateSpecification.search(filterRequest.keyword())
                        .and(CandidateSpecification.hasSkill(filterRequest.skill()))
                        .and(CandidateSpecification.minExperience(
                                filterRequest.minExperience()))
                        .and(CandidateSpecification.maxExperience(
                                filterRequest.maxExperience()))
                        .and(CandidateSpecification.hasNoticePeriod(
                                filterRequest.noticePeriod()))
                        .and(CandidateSpecification.hasLocation(
                                filterRequest.location()))
                        .and(CandidateSpecification.hasCompany(
                                filterRequest.currentCompany()));

        Page<CandidateResponseDto> response = candidateRepository
                .findAll(specification, pageable)
                .map(candidateMapper::toResponseDto);

        log.info("Candidate filtering completed. Found {} candidates",
                response.getTotalElements());

        return response;
    }
}

