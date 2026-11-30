package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.CourseSection;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CourseSectionRepository;
import com.mooc.onlinemooc.service.CourseSectionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseSectionServiceImpl
        implements CourseSectionService {

    private final CourseSectionRepository courseSectionRepository;

    public CourseSectionServiceImpl(
            CourseSectionRepository courseSectionRepository) {
        this.courseSectionRepository = courseSectionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseSection getSectionById(Long id) {
        return courseSectionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Course section not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSection> getAllSections() {
        return courseSectionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseSection> getSectionsByCourse(Long courseId) {
        return courseSectionRepository
                .findByCourseIdOrderBySortOrderAsc(courseId);
    }

    @Override
    public CourseSection createSection(CourseSection section) {
        return courseSectionRepository.save(section);
    }

    @Override
    public CourseSection updateSection(
            Long id,
            CourseSection updatedSection) {
        CourseSection existingSection = getSectionById(id);

        existingSection.setTitle(updatedSection.getTitle());
        existingSection.setDescription(updatedSection.getDescription());

        if (updatedSection.getSortOrder() != null) {
            existingSection.setSortOrder(updatedSection.getSortOrder());
        }

        return courseSectionRepository.save(existingSection);
    }

    @Override
    public void deleteSection(Long id) {
        CourseSection section = getSectionById(id);
        courseSectionRepository.delete(section);
    }
}
