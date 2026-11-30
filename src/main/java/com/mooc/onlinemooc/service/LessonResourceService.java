package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.LessonResource;

import java.util.List;

public interface LessonResourceService {

    LessonResource getResourceById(Long id);

    List<LessonResource> getAllResources();

    List<LessonResource> getResourcesByLesson(Long lessonId);

    LessonResource createResource(LessonResource resource);

    LessonResource updateResource(
            Long id,
            LessonResource updatedResource);

    void deleteResource(Long id);
}
