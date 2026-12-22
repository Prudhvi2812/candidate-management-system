
-- Candidate search and filtering indexes

CREATE INDEX idx_candidate_name
    ON candidates(name);

CREATE INDEX idx_candidate_experience
    ON candidates(experience);

CREATE INDEX idx_candidate_notice_period
    ON candidates(notice_period);

CREATE INDEX idx_candidate_location
    ON candidates(current_location);

CREATE INDEX idx_candidate_company
    ON candidates(current_company);


-- Skills search index

CREATE INDEX idx_candidate_skill
    ON candidate_skills(skill);
