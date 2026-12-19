package com.contoso.survey.survey_main.repository;

import com.contoso.survey.survey_main.models.ResumeClassifierContainer;
import com.azure.spring.data.cosmos.repository.CosmosRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeClassifierContainerRepository extends CosmosRepository<ResumeClassifierContainer, String> {
}