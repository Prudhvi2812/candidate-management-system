
        package com.example.candidate_management_system.integration;

import com.example.candidate_management_system.enums.NoticePeriod;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class CandidateIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void candidateCompleteFlow_shouldWorkSuccessfully() throws Exception {

        // Generate a unique email for every test execution
        String email = "integration-" + UUID.randomUUID() + "@gmail.com";

        String noticePeriod = NoticePeriod.values()[0].name();

        // 1. CREATE CANDIDATE

        Map<String, Object> createRequest = Map.of(
                "name", "Integration John",
                "email", email,
                "experience", new BigDecimal("3.5"),
                "skills", List.of("Java", "Spring Boot"),
                "noticePeriod", noticePeriod,
                "currentCompany", "ABC Company",
                "currentLocation", "Hyderabad"
        );

        MvcResult createResult = mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Integration John"))
                .andExpect(jsonPath("$.email").value(email))
                .andReturn();

        // Extract generated candidate ID
        long candidateId = objectMapper
                .readTree(createResult.getResponse().getContentAsString())
                .get("id")
                .asLong();

        assertTrue(candidateId > 0);

        // 2. GET CANDIDATE BY ID

        mockMvc.perform(get("/api/candidates/{candidateId}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(candidateId))
                .andExpect(jsonPath("$.name").value("Integration John"));

        // 3. GET ALL CANDIDATES

        mockMvc.perform(get("/api/candidates")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber());

        // 4. SEARCH CANDIDATES

        mockMvc.perform(get("/api/candidates/search")
                        .param("keyword", "Integration John")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value(email));

        // 5. FILTER CANDIDATES

        mockMvc.perform(get("/api/candidates/filter")
                        .param("skill", "Java")
                        .param("location", "Hyderabad")
                        .param("minExperience", "2.0")
                        .param("maxExperience", "5.0")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // 6. UPDATE CANDIDATE

        Map<String, Object> updateRequest = Map.of(
                "name", "Updated Integration John",
                "email", email,
                "experience", new BigDecimal("4.5"),
                "skills", List.of("Java", "Spring Boot", "Microservices"),
                "noticePeriod", noticePeriod,
                "currentCompany", "XYZ Company",
                "currentLocation", "Hyderabad"
        );

        mockMvc.perform(put("/api/candidates/{candidateId}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Integration John"))
                .andExpect(jsonPath("$.experience").value(4.5));

        // Verify updated data from database through GET API

        mockMvc.perform(get("/api/candidates/{candidateId}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Integration John"))
                .andExpect(jsonPath("$.currentCompany").value("XYZ Company"));

        // 7. DELETE CANDIDATE

        mockMvc.perform(delete("/api/candidates/{candidateId}", candidateId))
                .andExpect(status().isNoContent());

        // 8. VERIFY DELETED CANDIDATE

        mockMvc.perform(get("/api/candidates/{candidateId}", candidateId))
                .andExpect(status().isNotFound());
    }
}
