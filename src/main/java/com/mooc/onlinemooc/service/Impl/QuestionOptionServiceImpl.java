package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.QuestionOption;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.QuestionOptionRepository;
import com.mooc.onlinemooc.service.QuestionOptionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuestionOptionServiceImpl
        implements QuestionOptionService {

    private final QuestionOptionRepository questionOptionRepository;

    public QuestionOptionServiceImpl(
            QuestionOptionRepository questionOptionRepository) {
        this.questionOptionRepository = questionOptionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionOption getOptionById(Long id) {
        return questionOptionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Question option not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionOption> getAllOptions() {
        return questionOptionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionOption> getOptionsByQuestion(Long questionId) {
        return questionOptionRepository.findByQuestionId(questionId);
    }

    @Override
    public QuestionOption createOption(QuestionOption option) {
        return questionOptionRepository.save(option);
    }

    @Override
    public QuestionOption updateOption(
            Long id,
            QuestionOption updatedOption) {
        QuestionOption existingOption = getOptionById(id);

        existingOption.setOptionText(updatedOption.getOptionText());
        existingOption.setCorrect(updatedOption.isCorrect());

        return questionOptionRepository.save(existingOption);
    }

    @Override
    public void deleteOption(Long id) {
        QuestionOption option = getOptionById(id);
        questionOptionRepository.delete(option);
    }
}
