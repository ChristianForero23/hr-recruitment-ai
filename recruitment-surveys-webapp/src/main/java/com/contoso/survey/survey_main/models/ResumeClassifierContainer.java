package com.contoso.survey.survey_main.models;

import com.azure.spring.data.cosmos.core.mapping.Container;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Container(containerName = "resume_classifier_container")
public class ResumeClassifierContainer {

    @Id
    private String id = UUID.randomUUID().toString();

    private String clasificacion;
    private String explicacion;
    private String resume_estructured_id;
    private Survey survey;
}
