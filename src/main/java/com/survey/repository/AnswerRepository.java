
package com.survey.repository;

import com.survey.entity.Answer;
import com.survey.entity.Question;
import com.survey.entity.Response;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.survey.entity.Option;
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    boolean existsBySelectedOption(Option selectedOption);

    List<Answer> findByResponse(Response response);

    List<Answer> findByQuestion(Question question);

    List<Answer> findByResponseAndQuestion(Response response, Question question);

    long countByQuestion(Question question);
}
