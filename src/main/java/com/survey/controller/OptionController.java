
package com.survey.controller;

import com.survey.entity.Option;
import com.survey.entity.Question;
import com.survey.service.OptionService;
import com.survey.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/options")
public class OptionController {

    private final OptionService optionService;
    private final QuestionService questionService;

    public OptionController(
            OptionService optionService,
            QuestionService questionService) {

        this.optionService = optionService;
        this.questionService = questionService;
    }

    @PostMapping
    public ResponseEntity<?> createOption(
            @RequestParam Long questionId,
            @RequestBody Option option) {

        try {
            Question question =
                    questionService.getQuestionById(questionId);

            option.setQuestion(question);

            Option savedOption =
                    optionService.createOption(option);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedOption);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Option>> getAllOptions() {
        return ResponseEntity.ok(
                optionService.getAllOptions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOptionById(
            @PathVariable Long id) {

        try {
            return ResponseEntity.ok(
                    optionService.getOptionById(id));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/question/{questionId}")
    public ResponseEntity<?> getOptionsByQuestion(
            @PathVariable Long questionId) {

        try {
            Question question =
                    questionService.getQuestionById(questionId);

            return ResponseEntity.ok(
                    optionService.getOptionsByQuestion(question));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOption(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        try {
            String optionText = request.get("optionText");

            if (optionText == null || optionText.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error",
                                "Option text is required"));
            }

            return ResponseEntity.ok(
                    optionService.updateOption(id, optionText));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOption(
            @PathVariable Long id) {

        try {
            optionService.getOptionById(id);
            optionService.deleteOption(id);

            return ResponseEntity.ok(
                    Map.of("message",
                            "Option deleted successfully"));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
