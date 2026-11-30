package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.QuizScheduleRequest;
import com.mooc.onlinemooc.dto.QuizScheduleResponse;
import com.mooc.onlinemooc.dto.QuizScheduleUpdateRequest;

import java.util.List;

public interface QuizScheduleService {

    QuizScheduleResponse getScheduleById(Long id);

    List<QuizScheduleResponse> getSchedulesByQuiz(Long quizId);

    QuizScheduleResponse createSchedule(
            QuizScheduleRequest request);

    QuizScheduleResponse updateSchedule(
            Long id,
            QuizScheduleUpdateRequest request);

    void deleteSchedule(Long id);
}
