package com.contoso.survey.survey_main.repository;

import org.springframework.stereotype.Repository;
import com.contoso.survey.survey_main.models.UserCandidate;
import com.azure.spring.data.cosmos.repository.CosmosRepository;

@Repository
public interface UserCandidateRepository extends CosmosRepository<UserCandidate, String> {

}
