package com.example.candidate_management_system.repository;

import com.example.candidate_management_system.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate,Long>, JpaSpecificationExecutor<Candidate> {
boolean existsByEmail(String email);
boolean existsByPhone(String phone);
}
