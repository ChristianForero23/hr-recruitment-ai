package com.contoso.survey.survey_main.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.contoso.survey.survey_main.models.UserCandidate;
import com.contoso.survey.survey_main.repository.UserCandidateRepository;

@Service
public class UserCandidateService {
    private final UserCandidateRepository userCandidateRepository;

    @Autowired
    public UserCandidateService(UserCandidateRepository userCandidateRepository) {
        this.userCandidateRepository = userCandidateRepository;
    }

    public List<UserCandidate> getAll() {
        List<UserCandidate> users = new ArrayList<>();
        userCandidateRepository.findAll().forEach(users::add);
        return users;
    }

    public UserCandidate getById(String id) {
        return userCandidateRepository.findById(id).orElse(null);
    }
}
