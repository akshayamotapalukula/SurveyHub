
package com.survey.controller;

import com.survey.entity.Answer;
import com.survey.entity.Option;
import com.survey.entity.Question;
import com.survey.entity.Response;
import com.survey.service.AnswerService;
import com.survey.service.OptionService;
import com.survey.service.QuestionService;
import com.survey.service.ResponseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    private final AnswerService answerService;
    private final ResponseService responseService;
    private final QuestionService questionService;
    private final OptionService optionService;

    public AnswerController(
            AnswerService answerService,
            ResponseService responseService,
            QuestionService questionService,
            OptionService optionService) {

        this.answerService = answerService;
        this.responseService = responseService;
        this.questionService = questionService;
        this.optionService = optionService;
    }

    @PostMapping
    public ResponseEntity<?> saveAnswer(
            @RequestParam Long responseId,
            @RequestParam Long questionId,
            @RequestParam(required = false) Long optionId,
            @RequestBody Map<String, String> request) {

        try {
            Response response = responseService.getResponseById(responseId);
            Question question = questionService.getQuestionById(questionId);

            if (!response.getSurvey().getId()
                    .equals(question.getSurvey().getId())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Question does not belong to this survey"));
            }

            Answer answer = new Answer();
            answer.setResponse(response);
            answer.setQuestion(question);

            String answerText = request.get("answerText");

            if (answerText != null) {
                answer.setAnswerText(answerText);
            }

            if (optionId != null) {
                Option option = optionService.getOptionById(optionId);

                if (!option.getQuestion().getId().equals(questionId)) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error",
                                    "Option does not belong to this question"));
                }

                answer.setSelectedOption(option);
            }

            if (optionId == null &&
                    (answerText == null || answerText.isBlank())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Answer is required"));
            }

            Answer savedAnswer = answerService.saveAnswer(answer);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Answer saved successfully",
                            "answerId", savedAnswer.getId()
                    ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Answer>> getAllAnswers() {
        return ResponseEntity.ok(answerService.getAllAnswers());
    }

    @GetMapping("/response/{responseId}")
    public ResponseEntity<?> getAnswersByResponse(
            @PathVariable Long responseId) {

        try {
            Response response = responseService.getResponseById(responseId);

            return ResponseEntity.ok(
                    answerService.getAnswersByResponse(response));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/question/{questionId}")
    public ResponseEntity<?> getAnswersByQuestion(
            @PathVariable Long questionId) {

        try {
            Question question = questionService.getQuestionById(questionId);

            return ResponseEntity.ok(
                    answerService.getAnswersByQuestion(question));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/question/{questionId}/count")
    public ResponseEntity<?> getAnswerCount(
            @PathVariable Long questionId) {

        try {
            Question question = questionService.getQuestionById(questionId);

            return ResponseEntity.ok(
                    Map.of(
                            "questionId", questionId,
                            "totalAnswers",
                            answerService.getAnswerCount(question)
                    ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
