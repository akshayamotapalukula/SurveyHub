
package com.survey.controller;

import com.survey.entity.Question;
import com.survey.entity.Survey;
import com.survey.service.QuestionService;
import com.survey.service.SurveyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final SurveyService surveyService;

    public QuestionController(
            QuestionService questionService,
            SurveyService surveyService) {

        this.questionService = questionService;
        this.surveyService = surveyService;
    }

    @PostMapping
    public ResponseEntity<?> createQuestion(
            @RequestParam Long surveyId,
            @RequestBody Question question) {

        Survey survey = surveyService.getSurveyById(surveyId)
                .orElse(null);

        if (survey == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Survey not found"));
        }

        question.setSurvey(survey);

        Question savedQuestion =
                questionService.createQuestion(question);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedQuestion);
    }

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        return ResponseEntity.ok(
                questionService.getAllQuestions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionById(
            @PathVariable Long id) {

        try {
            return ResponseEntity.ok(
                    questionService.getQuestionById(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/survey/{surveyId}")
    public ResponseEntity<?> getQuestionsBySurvey(
            @PathVariable Long surveyId) {

        Survey survey = surveyService.getSurveyById(surveyId)
                .orElse(null);

        if (survey == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Survey not found"));
        }

        return ResponseEntity.ok(
                questionService.getQuestionsBySurvey(survey));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestion(
            @PathVariable Long id,
            @RequestBody Question updatedQuestion) {

        try {
            return ResponseEntity.ok(
                    questionService.updateQuestion(
                            id, updatedQuestion));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuestion(
            @PathVariable Long id) {

        try {
            questionService.getQuestionById(id);
            questionService.deleteQuestion(id);

            return ResponseEntity.ok(
                    Map.of("message",
                            "Question deleted successfully"));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
