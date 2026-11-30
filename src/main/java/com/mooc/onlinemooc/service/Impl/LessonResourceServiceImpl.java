package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.LessonResource;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.LessonResourceRepository;
import com.mooc.onlinemooc.service.LessonResourceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LessonResourceServiceImpl
        implements LessonResourceService {

    private final LessonResourceRepository lessonResourceRepository;

    public LessonResourceServiceImpl(
            LessonResourceRepository lessonResourceRepository) {
        this.lessonResourceRepository = lessonResourceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public LessonResource getResourceById(Long id) {
        return lessonResourceRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Lesson resource not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonResource> getAllResources() {
        return lessonResourceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonResource> getResourcesByLesson(Long lessonId) {
        return lessonResourceRepository.findByLessonId(lessonId);
    }

    @Override
    public LessonResource createResource(LessonResource resource) {
        return lessonResourceRepository.save(resource);
    }

    @Override
    public LessonResource updateResource(
            Long id,
            LessonResource updatedResource) {
        LessonResource existingResource = getResourceById(id);

        existingResource.setName(updatedResource.getName());
        existingResource.setResourceUrl(
                updatedResource.getResourceUrl());
        existingResource.setResourceType(
                updatedResource.getResourceType());

        return lessonResourceRepository.save(existingResource);
    }

    @Override
    public void deleteResource(Long id) {
        LessonResource resource = getResourceById(id);
        lessonResourceRepository.delete(resource);
    }
}
