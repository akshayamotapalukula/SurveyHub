
package com.survey.service;

import com.survey.entity.Question;
import com.survey.entity.Survey;
import com.survey.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question createQuestion(Question question) {

        question.setCreatedAt(LocalDateTime.now());

        return questionRepository.save(question);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsBySurvey(Survey survey) {
        return questionRepository.findBySurveyOrderByDisplayOrderAsc(survey);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Question not found"));
    }

    public Question updateQuestion(Long id, Question updatedQuestion) {

        Question question = getQuestionById(id);

        question.setQuestionText(updatedQuestion.getQuestionText());
        question.setQuestionType(updatedQuestion.getQuestionType());
        question.setRequired(updatedQuestion.isRequired());
        question.setDisplayOrder(updatedQuestion.getDisplayOrder());

        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }
}
