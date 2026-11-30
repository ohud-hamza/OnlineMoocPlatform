package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.QuestionOption;

import java.util.List;

public interface QuestionOptionService {

    QuestionOption getOptionById(Long id);

    List<QuestionOption> getAllOptions();

    List<QuestionOption> getOptionsByQuestion(Long questionId);

    QuestionOption createOption(QuestionOption option);

    QuestionOption updateOption(
            Long id,
            QuestionOption updatedOption);

    void deleteOption(Long id);
}
