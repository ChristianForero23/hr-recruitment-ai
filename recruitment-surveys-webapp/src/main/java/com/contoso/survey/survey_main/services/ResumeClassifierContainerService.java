package com.contoso.survey.survey_main.services;

import com.contoso.survey.survey_main.commons.Constant;
import com.contoso.survey.survey_main.models.ResumeClassifierContainer;
import com.contoso.survey.survey_main.models.ValidationResponse;
import com.contoso.survey.survey_main.repository.ResumeClassifierContainerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@Service
public class ResumeClassifierContainerService {

    private final ResumeClassifierContainerRepository resumeClassifierContainerRepository;

    public ResumeClassifierContainerService(ResumeClassifierContainerRepository resumeClassifierContainerRepository) {
        this.resumeClassifierContainerRepository = resumeClassifierContainerRepository;
    }

    public List<ResumeClassifierContainer> getAll() {
        return StreamSupport.stream(resumeClassifierContainerRepository.findAll().spliterator(), false)
                .toList();
    }

    public Optional<ResumeClassifierContainer> getById(String idResumeClasificator) {
        return resumeClassifierContainerRepository.findById(idResumeClasificator);
    }
    public ResumeClassifierContainer save(ResumeClassifierContainer resumeClassifierContainer){
        return resumeClassifierContainerRepository.save(resumeClassifierContainer);
    }

    public ValidationResponse validateDataForm(String idResumeClassifierContainer, String idSurvey) {
        Optional<ResumeClassifierContainer> resumeClassifierContainer = getById(idResumeClassifierContainer);
        ValidationResponse validationResponse;
        if (resumeClassifierContainer.isEmpty()) {
            validationResponse = ValidationResponse.builder()
                    .isValid(Boolean.FALSE)
                    .message("The form URL is invalid")
                    .urlImage(Constant.IMAGE_ERROR_FORM)
                    .build();
        } else if (!resumeClassifierContainer.get().getSurvey().getId().equals(idSurvey)){
            validationResponse = ValidationResponse.builder()
                    .isValid(Boolean.FALSE)
                    .message("The survey does not exist")
                    .urlImage(Constant.IMAGE_ERROR_FORM)
                    .build();
        } else if (resumeClassifierContainer.get().getSurvey().getAnswered()){
            validationResponse = ValidationResponse.builder()
                    .isValid(Boolean.FALSE)
                    .message("The survey has already been completed")
                    .urlImage(Constant.IMAGE_WELCOME)
                    .build();

        } else {
            validationResponse = ValidationResponse.builder()
                    .isValid(Boolean.TRUE)
                    .urlImage(Constant.IMAGE_WELCOME)
                    .resumeClassifierContainer(resumeClassifierContainer.get())
                    .build();
        }
        return validationResponse;
    }

}
