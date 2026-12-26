
package com.survey.service;

import com.survey.entity.Response;
import com.survey.entity.Survey;
import com.survey.repository.ResponseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ResponseService {

    private final ResponseRepository responseRepository;

    public ResponseService(ResponseRepository responseRepository) {
        this.responseRepository = responseRepository;
    }

    public Response submitResponse(Response response) {

        response.setSubmittedAt(LocalDateTime.now());

        return responseRepository.save(response);
    }

    public List<Response> getAllResponses() {
        return responseRepository.findAll();
    }

    public List<Response> getResponsesBySurvey(Survey survey) {
        return responseRepository.findBySurveyOrderBySubmittedAtDesc(survey);
    }

    public Response getResponseById(Long id) {
        return responseRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Response not found"));
    }

    public long getResponseCount(Survey survey) {
        return responseRepository.countBySurvey(survey);
    }

    public void deleteResponse(Long id) {
        responseRepository.deleteById(id);
    }
}
