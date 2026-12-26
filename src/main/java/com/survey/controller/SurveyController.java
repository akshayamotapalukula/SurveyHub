
package com.survey.controller;

import com.survey.entity.Survey;
import com.survey.entity.User;
import com.survey.service.SurveyService;
import com.survey.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {

    private final SurveyService surveyService;
    private final UserService userService;

    public SurveyController(
            SurveyService surveyService,
            UserService userService) {

        this.surveyService = surveyService;
        this.userService = userService;
    }

    private User getLoggedInUser(Authentication authentication) {

        return userService.getUserByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Survey getAuthorizedSurvey(
            Long id,
            Authentication authentication) {

        Survey survey = surveyService.getSurveyById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey not found"));

        User loggedInUser = getLoggedInUser(authentication);

        if (!isAdmin(authentication)
                && (survey.getUser() == null
                || !survey.getUser().getId().equals(loggedInUser.getId()))) {

            throw new AccessDeniedException(
                    "You are not allowed to access this survey");
        }

        return survey;
    }

    @PostMapping
    public ResponseEntity<?> createSurvey(
            @RequestBody Survey survey,
            Authentication authentication) {

        User loggedInUser = getLoggedInUser(authentication);

        survey.setUser(loggedInUser);

        Survey savedSurvey = surveyService.createSurvey(survey);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedSurvey);
    }

    @GetMapping
    public ResponseEntity<List<Survey>> getAllSurveys(
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return ResponseEntity.ok(
                    surveyService.getAllSurveys());
        }

        User loggedInUser = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                surveyService.getSurveysByUser(loggedInUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSurveyById(
            @PathVariable Long id,
            Authentication authentication) {

        Survey survey = getAuthorizedSurvey(id, authentication);

        return ResponseEntity.ok(survey);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getSurveysByUser(
            @PathVariable Long userId,
            Authentication authentication) {

        User loggedInUser = getLoggedInUser(authentication);

        if (!isAdmin(authentication)
                && !loggedInUser.getId().equals(userId)) {

            throw new AccessDeniedException(
                    "You cannot view another user's surveys");
        }

        User requestedUser = userService.getUserById(userId)
                .orElse(null);

        if (requestedUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        return ResponseEntity.ok(
                surveyService.getSurveysByUser(requestedUser));
    }

    @GetMapping("/share/{token}")
    public ResponseEntity<?> getSurveyByShareToken(
            @PathVariable String token) {

        return surveyService.getSurveyByShareToken(token)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSurvey(
            @PathVariable Long id,
            @RequestBody Survey survey,
            Authentication authentication) {

        getAuthorizedSurvey(id, authentication);

        try {
            return ResponseEntity.ok(
                    surveyService.updateSurvey(id, survey));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateSurveyStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        getAuthorizedSurvey(id, authentication);

        try {
            return ResponseEntity.ok(
                    surveyService.updateSurveyStatus(id, status));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSurvey(
            @PathVariable Long id,
            Authentication authentication) {

        getAuthorizedSurvey(id, authentication);

        surveyService.deleteSurvey(id);

        return ResponseEntity.ok(
                Map.of("message", "Survey deleted successfully"));
    }
}
