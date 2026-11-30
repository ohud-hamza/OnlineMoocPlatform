package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.CourseScheduleRequest;
import com.mooc.onlinemooc.dto.CourseScheduleResponse;
import com.mooc.onlinemooc.dto.CourseScheduleUpdateRequest;

import java.util.List;

public interface CourseScheduleService {

    CourseScheduleResponse getScheduleById(Long id);

    List<CourseScheduleResponse> getSchedulesByCourse(Long courseId);

    List<CourseScheduleResponse> getUpcomingSchedules(Long courseId);

    CourseScheduleResponse createSchedule(CourseScheduleRequest request);

    CourseScheduleResponse updateSchedule(
            Long id,
            CourseScheduleUpdateRequest request);

    void deleteSchedule(Long id);
}
