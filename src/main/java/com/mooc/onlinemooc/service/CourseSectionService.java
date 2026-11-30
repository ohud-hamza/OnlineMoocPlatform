package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.CourseSection;

import java.util.List;

public interface CourseSectionService {

    CourseSection getSectionById(Long id);

    List<CourseSection> getAllSections();

    List<CourseSection> getSectionsByCourse(Long courseId);

    CourseSection createSection(CourseSection section);

    CourseSection updateSection(
            Long id,
            CourseSection updatedSection);

    void deleteSection(Long id);
}
