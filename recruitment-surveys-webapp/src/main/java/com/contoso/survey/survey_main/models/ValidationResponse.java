package com.contoso.survey.survey_main.models;

import lombok.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ValidationResponse {
    private Boolean isValid;
    private String message;
    private String urlImage;
    private ResumeClassifierContainer resumeClassifierContainer;
}
