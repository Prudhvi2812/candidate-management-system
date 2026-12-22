package com.example.candidate_management_system.mapper;

import ch.qos.logback.core.model.ComponentModel;
import com.example.candidate_management_system.dto.CandidateRequestDto;
import com.example.candidate_management_system.dto.CandidateResponseDto;
import com.example.candidate_management_system.entity.Candidate;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CandidateMapper {
    Candidate toEntity(CandidateRequestDto candidateRequestDto);
    CandidateResponseDto toResponseDto(Candidate candidate);
    void updateEntity(CandidateRequestDto request, @MappingTarget Candidate candidate);

}
