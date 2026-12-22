
CREATE TABLE candidate_skills (

                                  candidate_id BIGINT NOT NULL,

                                  skill VARCHAR(100) NOT NULL,

                                  CONSTRAINT fk_candidate_skills_candidate
                                      FOREIGN KEY (candidate_id)
                                          REFERENCES candidates(id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT uk_candidate_skill
                                      UNIQUE (candidate_id, skill)
);
