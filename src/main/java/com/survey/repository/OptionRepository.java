
package com.survey.repository;

import com.survey.entity.Option;
import com.survey.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OptionRepository extends JpaRepository<Option, Long> {

    List<Option> findByQuestion(Question question);

    List<Option> findByQuestionOrderByDisplayOrderAsc(Question question);

    void deleteByQuestion(Question question);
}
