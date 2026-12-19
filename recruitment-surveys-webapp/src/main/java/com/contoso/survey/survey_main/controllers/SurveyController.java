package com.contoso.survey.survey_main.controllers;

import java.util.List;

import com.contoso.survey.survey_main.models.*;
import com.contoso.survey.survey_main.services.ResumeClassifierContainerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.contoso.survey.survey_main.services.UserCandidateService;
import com.contoso.survey.survey_main.commons.Constant;

@Controller
public class SurveyController {


    private final UserCandidateService userCandidateService;
    private final ResumeClassifierContainerService resumeClassifierContainerService;

    public SurveyController(UserCandidateService userCandidateService, ResumeClassifierContainerService resumeClassifierContainerService) {
        this.userCandidateService = userCandidateService;
        this.resumeClassifierContainerService = resumeClassifierContainerService;
    }

    @GetMapping("/success")
    public String successPage(Model model) {
        model.addAttribute("message", "Your application has been submitted successfully!");
        return "Success";
    }


    @PostMapping("/save")
    public String saveForm(@ModelAttribute("SurveyModel") Survey survey,
                          @RequestParam(value = "id") String id,
                          @RequestParam(value="idSurvey") String idSurvey,
                          Model model) {
        try {
            ValidationResponse validationResponse = resumeClassifierContainerService.validateDataForm(id, idSurvey);
            ResumeClassifierContainer resumeClassifierContainer;
            if (validationResponse.getIsValid()) {
                resumeClassifierContainer = validationResponse.getResumeClassifierContainer();
                survey.setId(resumeClassifierContainer.getSurvey().getId());
                survey.setAnswered(Boolean.TRUE);
                resumeClassifierContainer.setSurvey(survey);
                resumeClassifierContainerService.save(resumeClassifierContainer);
                return "redirect:/success";
            } else {
                String fragmentName = Constant.MODEL_ATTRIBUTE_FRAGMENT_ERROR_SECTION;
                model.addAttribute(Constant.MODEL_ATTRIBUTE_MESSAGE_ERROR, validationResponse.getMessage());
                model.addAttribute(Constant.MODEL_ATTRIBUTE_IMAGE_URL, validationResponse.getUrlImage());
                model.addAttribute(Constant.MODEL_ATTRIBUTE_ANSWERED, Boolean.TRUE);
                model.addAttribute(Constant.MODEL_ATTRIBUTE_FRAGMENT, fragmentName);
                return "Survey";
            }

        } catch (Exception e) {
            String fragmentName = Constant.MODEL_ATTRIBUTE_FRAGMENT_ERROR_SECTION;
            model.addAttribute(Constant.MODEL_ATTRIBUTE_MESSAGE_ERROR, "Error saving the application: " + e.getMessage());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_IMAGE_URL, Constant.IMAGE_ERROR_FORM);
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ANSWERED, Boolean.TRUE);
            model.addAttribute(Constant.MODEL_ATTRIBUTE_FRAGMENT, fragmentName);
            return "Survey";
        }
    }

    @GetMapping("/getUsers")
    public String get(@RequestParam() Model model) {
        try {
            List<UserCandidate> userCandidates = userCandidateService.getAll();
            model.addAttribute("userCandidates", userCandidates);
            return "UserCandidatesList";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading users: " + e.getMessage());
            return "UserCandidatesList";
        }
    }

    @GetMapping("/")
    public String viewForm(@RequestParam(name = "id") String id,
                                    @RequestParam(name = "idSurvey") String idSurvey,
                                    Model model) {
        String fragmentName = "";
        ValidationResponse validationResponse = resumeClassifierContainerService.validateDataForm(id, idSurvey);
        if (validationResponse.getIsValid()) {
            ResumeClassifierContainer resumeClassifierContainer = validationResponse.getResumeClassifierContainer();
            switch (resumeClassifierContainer.getClasificacion()) {
                case Constant.LOGISTICS_ASSISTANT -> fragmentName = Constant.FORM_LOGISTICS_ASSISTANT;
                case Constant.SALES_EXECUTIVE_ROL -> fragmentName = Constant.FORM_SALES_EXECUTIVE_ROL;
                case Constant.PRODUCTION_OPERATOR -> fragmentName = Constant.FORM_PRODUCTION_OPERATOR;
                default ->  fragmentName = Constant.FORM_SALES_EXECUTIVE_ROL;
            }
            model.addAttribute(Constant.MODEL_ATTRIBUTE_SURVEY_MODEL, resumeClassifierContainer.getSurvey());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ANSWERED, Boolean.FALSE);
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ROLE_NAME, resumeClassifierContainer.getClasificacion());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ID, resumeClassifierContainer.getId());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ID_SURVEY, resumeClassifierContainer.getSurvey().getId());
        } else {
            fragmentName = Constant.MODEL_ATTRIBUTE_FRAGMENT_ERROR_SECTION;
            model.addAttribute(Constant.MODEL_ATTRIBUTE_MESSAGE_ERROR, validationResponse.getMessage());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_IMAGE_URL, validationResponse.getUrlImage());
            model.addAttribute(Constant.MODEL_ATTRIBUTE_ANSWERED, Boolean.TRUE);
        }


        model.addAttribute(Constant.MODEL_ATTRIBUTE_FRAGMENT, fragmentName);

        return "Survey";
    }
}