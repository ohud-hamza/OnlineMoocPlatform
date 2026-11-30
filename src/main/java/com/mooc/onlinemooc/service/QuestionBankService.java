package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.QuestionBankRequest;
import com.mooc.onlinemooc.dto.QuestionBankResponse;
import com.mooc.onlinemooc.dto.QuestionBankUpdateRequest;

import java.util.List;

public interface QuestionBankService {

    QuestionBankResponse getBankById(Long id);

    List<QuestionBankResponse> getBanksByCourse(Long courseId);

    QuestionBankResponse createBank(QuestionBankRequest request);

    QuestionBankResponse updateBank(
            Long id,
            QuestionBankUpdateRequest request);

    void deleteBank(Long id);

    QuestionBankResponse attachQuestion(
            Long bankId,
            Long questionId);

    QuestionBankResponse detachQuestion(
            Long bankId,
            Long questionId);
}
