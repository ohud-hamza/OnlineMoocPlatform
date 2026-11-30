package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.AssignmentAnalyticsResponse;

import java.util.List;

/**
 * The numbers behind one assignment or a whole course, read from the hand-ins
 * themselves so a re-run always reports the same thing.
 */
public interface AssignmentAnalyticsService {

    AssignmentAnalyticsResponse getAssignmentAnalytics(Long assignmentId);

    List<AssignmentAnalyticsResponse> getCourseAnalytics(Long courseId);
}
