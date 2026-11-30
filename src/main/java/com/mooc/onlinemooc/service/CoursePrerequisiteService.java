package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.CoursePrerequisiteRequest;
import com.mooc.onlinemooc.dto.CoursePrerequisiteResponse;

import java.util.List;

public interface CoursePrerequisiteService {

    CoursePrerequisiteResponse getPrerequisiteById(Long id);

    List<CoursePrerequisiteResponse> getPrerequisitesByCourse(Long courseId);

    CoursePrerequisiteResponse addPrerequisite(
            CoursePrerequisiteRequest request);

    void removePrerequisite(Long id);
}
