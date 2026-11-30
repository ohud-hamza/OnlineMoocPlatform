package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.CourseComparisonResponse;

import java.util.List;

public interface CourseComparisonService {

    // Two to five distinct courses are compared side by side
    List<CourseComparisonResponse> compareCourses(List<Long> courseIds);
}
