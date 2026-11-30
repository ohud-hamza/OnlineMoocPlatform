package com.mooc.onlinemooc.dto;

import com.mooc.onlinemooc.entity.QuestionType;

import java.math.BigDecimal;
import java.util.List;

/**
 * One question of the paper handed to the student. Options are shuffled and
 * carry no hint about the right answer.
 */
public record QuizQuestionView(
        Long questionId,
        String questionText,
        QuestionType questionType,
        BigDecimal marks,
        List<QuizOptionView> options) {
}
