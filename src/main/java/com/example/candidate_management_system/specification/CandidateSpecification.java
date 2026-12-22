package com.example.candidate_management_system.specification;

import com.example.candidate_management_system.entity.Candidate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public class CandidateSpecification {

    // Search by name, email or skills
    public static Specification<Candidate> search(String keyword) {

        return (root, query, criteriaBuilder) -> {

            if (keyword == null || keyword.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String searchValue =
                    "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return criteriaBuilder.or(

                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("name")),
                            searchValue
                    ),

                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("email")),
                            searchValue
                    ),

                    criteriaBuilder.isMember(
                            keyword.trim(),
                            root.get("skills")
                    )
            );
        };
    }

    // Filter by skill
    public static Specification<Candidate> hasSkill(String skill) {

        return (root, query, criteriaBuilder) -> {

            if (skill == null || skill.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.isMember(
                    skill.trim(),
                    root.get("skills")
            );
        };
    }

    // Minimum experience
    public static Specification<Candidate> minExperience(
            BigDecimal minExperience) {

        return (root, query, criteriaBuilder) -> {

            if (minExperience == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("experience"),
                    minExperience
            );
        };
    }

    // Maximum experience
    public static Specification<Candidate> maxExperience(
            BigDecimal maxExperience) {

        return (root, query, criteriaBuilder) -> {

            if (maxExperience == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.lessThanOrEqualTo(
                    root.get("experience"),
                    maxExperience
            );
        };
    }

    // Filter by notice period
    public static Specification<Candidate> hasNoticePeriod(
            com.example.candidate_management_system.enums.NoticePeriod noticePeriod) {

        return (root, query, criteriaBuilder) -> {

            if (noticePeriod == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("noticePeriod"),
                    noticePeriod
            );
        };
    }

    // Filter by location
    public static Specification<Candidate> hasLocation(String location) {

        return (root, query, criteriaBuilder) -> {

            if (location == null || location.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("currentLocation")),
                    "%" + location.trim().toLowerCase(Locale.ROOT) + "%"
            );
        };
    }

    // Filter by current company
    public static Specification<Candidate> hasCompany(String currentCompany) {

        return (root, query, criteriaBuilder) -> {

            if (currentCompany == null || currentCompany.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("currentCompany")),
                    "%" + currentCompany.trim().toLowerCase(Locale.ROOT) + "%"
            );
        };
    }
}

