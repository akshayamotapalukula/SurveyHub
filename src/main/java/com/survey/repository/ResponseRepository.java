
package com.survey.repository;

import com.survey.entity.Response;
import com.survey.entity.Survey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.survey.entity.User;

public interface ResponseRepository extends JpaRepository<Response, Long> {
    boolean existsBySurveyAndUser(Survey survey, User user);

    List<Response> findBySurvey(Survey survey);

    long countBySurvey(Survey survey);

    List<Response> findBySurveyOrderBySubmittedAtDesc(Survey survey);
}
