
package com.survey.service;

import com.survey.entity.Option;
import com.survey.entity.Question;
import com.survey.repository.OptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OptionService {

    private final OptionRepository optionRepository;

    public OptionService(OptionRepository optionRepository) {
        this.optionRepository = optionRepository;
    }

    public Option createOption(Option option) {
        return optionRepository.save(option);
    }

    public List<Option> getAllOptions() {
        return optionRepository.findAll();
    }

    public List<Option> getOptionsByQuestion(Question question) {
        return optionRepository.findByQuestionOrderByDisplayOrderAsc(question);
    }

    public Option getOptionById(Long id) {
        return optionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Option not found"));
    }

    public Option updateOption(Long id, String optionText) {

        Option option = getOptionById(id);
        option.setOptionText(optionText);

        return optionRepository.save(option);
    }

    public void deleteOption(Long id) {
        optionRepository.deleteById(id);
    }
}
