package com.mooc.onlinemooc.dto;

/**
 * One answer option as the student sees it. The correct flag never leaves the
 * server.
 */
public record QuizOptionView(
        Long optionId,
        String optionText) {
}
