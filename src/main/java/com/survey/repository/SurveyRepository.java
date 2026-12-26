
package com.survey.repository;

import com.survey.entity.Survey;
import com.survey.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SurveyRepository extends JpaRepository<Survey, Long> {

    List<Survey> findByUser(User user);

    List<Survey> findByStatus(String status);

    Optional<Survey> findByShareToken(String shareToken);

    List<Survey> findByUserAndStatus(User user, String status);
}
