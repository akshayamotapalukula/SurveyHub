
package com.survey.service;

import com.survey.entity.Answer;
import com.survey.entity.Question;
import com.survey.entity.Response;
import com.survey.repository.AnswerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;

    public AnswerService(AnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    public Answer saveAnswer(Answer answer) {
        return answerRepository.save(answer);
    }

    public List<Answer> getAllAnswers() {
        return answerRepository.findAll();
    }

    public List<Answer> getAnswersByResponse(Response response) {
        return answerRepository.findByResponse(response);
    }

    public List<Answer> getAnswersByQuestion(Question question) {
        return answerRepository.findByQuestion(question);
    }

    public List<Answer> getAnswersByResponseAndQuestion(
            Response response, Question question) {

        return answerRepository.findByResponseAndQuestion(
                response, question);
    }

    public long getAnswerCount(Question question) {
        return answerRepository.countByQuestion(question);
    }

    public void deleteAnswer(Long id) {
        answerRepository.deleteById(id);
    }
}
