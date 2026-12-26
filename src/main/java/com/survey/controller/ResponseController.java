
package com.survey.controller;

import com.survey.entity.Response;
import com.survey.entity.Survey;
import com.survey.entity.User;
import com.survey.service.ResponseService;
import com.survey.service.SurveyService;
import com.survey.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/responses")
public class ResponseController {

    private final ResponseService responseService;
    private final SurveyService surveyService;
    private final UserService userService;

    public ResponseController(
            ResponseService responseService,
            SurveyService surveyService,
            UserService userService) {

        this.responseService = responseService;
        this.surveyService = surveyService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> submitResponse(
            @RequestParam Long surveyId,
            @RequestParam(required = false) Long userId,
            @RequestBody(required = false) Map<String, Object> request) {

        Survey survey = surveyService.getSurveyById(surveyId)
                .orElse(null);

        if (survey == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Survey not found"));
        }

        if (!"ACTIVE".equals(survey.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Survey is not active"));
        }

        Response response = new Response();
        response.setSurvey(survey);

        if (userId != null) {
            User user = userService.getUserById(userId)
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "User not found"));
            }

            response.setUser(user);
            response.setAnonymous(false);
        } else {
            response.setAnonymous(true);
        }

        Response savedResponse =
                responseService.submitResponse(response);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Response submitted successfully",
                        "responseId", savedResponse.getId()
                ));
    }

    @GetMapping
    public ResponseEntity<List<Response>> getAllResponses() {
        return ResponseEntity.ok(
                responseService.getAllResponses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getResponseById(
            @PathVariable Long id) {

        try {
            return ResponseEntity.ok(
                    responseService.getResponseById(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/survey/{surveyId}")
    public ResponseEntity<?> getResponsesBySurvey(
            @PathVariable Long surveyId) {

        Survey survey = surveyService.getSurveyById(surveyId)
                .orElse(null);

        if (survey == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Survey not found"));
        }

        return ResponseEntity.ok(
                responseService.getResponsesBySurvey(survey));
    }

    @GetMapping("/survey/{surveyId}/count")
    public ResponseEntity<?> getResponseCount(
            @PathVariable Long surveyId) {

        Survey survey = surveyService.getSurveyById(surveyId)
                .orElse(null);

        if (survey == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Survey not found"));
        }

        return ResponseEntity.ok(
                Map.of(
                        "surveyId", surveyId,
                        "totalResponses",
                        responseService.getResponseCount(survey)
                ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResponse(
            @PathVariable Long id) {

        try {
            responseService.getResponseById(id);
            responseService.deleteResponse(id);

            return ResponseEntity.ok(
                    Map.of("message",
                            "Response deleted successfully"));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
