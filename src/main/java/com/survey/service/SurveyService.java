
package com.survey.service;

import com.survey.entity.Survey;
import com.survey.entity.User;
import com.survey.repository.SurveyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SurveyService {

    private final SurveyRepository surveyRepository;

    public SurveyService(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
    }

    public Survey createSurvey(Survey survey) {
        survey.setStatus("DRAFT");
        survey.setCreatedAt(LocalDateTime.now());
        survey.setUpdatedAt(LocalDateTime.now());

        return surveyRepository.save(survey);
    }

    public List<Survey> getAllSurveys() {
        return surveyRepository.findAll();
    }

    public Optional<Survey> getSurveyById(Long id) {
        return surveyRepository.findById(id);
    }

    public List<Survey> getSurveysByUser(User user) {
        return surveyRepository.findByUser(user);
    }

    public Optional<Survey> getSurveyByShareToken(String token) {
        return surveyRepository.findByShareToken(token);
    }

    public Survey updateSurvey(Long id, Survey updatedSurvey) {

        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        survey.setTitle(updatedSurvey.getTitle());
        survey.setDescription(updatedSurvey.getDescription());
        survey.setUpdatedAt(LocalDateTime.now());

        return surveyRepository.save(survey);
    }

    public Survey updateSurveyStatus(Long id, String status) {

        Survey survey = surveyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        survey.setStatus(status);
        survey.setUpdatedAt(LocalDateTime.now());

        return surveyRepository.save(survey);
    }

    public void deleteSurvey(Long id) {
        surveyRepository.deleteById(id);
    }
}
