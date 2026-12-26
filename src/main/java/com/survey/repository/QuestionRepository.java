
package com.survey.repository;

import com.survey.entity.Question;
import com.survey.entity.Survey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findBySurvey(Survey survey);

    List<Question> findByQuestionType(String questionType);

    List<Question> findBySurveyOrderByDisplayOrderAsc(Survey survey);
}
