package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.CourseService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final AuditLogService auditLogService;

    public CourseServiceImpl(
            CourseRepository courseRepository,
            AuditLogService auditLogService) {
        this.courseRepository = courseRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Course not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Course createCourse(Course course) {
        Course savedCourse = courseRepository.save(course);

        auditLogService.record(
                "COURSE_CREATED",
                "Course",
                savedCourse.getId(),
                "title=" + savedCourse.getTitle()
                        + ", status=" + savedCourse.getStatus()
                        + ", price=" + savedCourse.getPrice());

        return savedCourse;
    }

    @Override
    public Course updateCourse(Long id, Course updatedCourse) {
        Course existingCourse = getCourseById(id);

        String previousTitle = existingCourse.getTitle();

        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setDescription(updatedCourse.getDescription());

        Course savedCourse = courseRepository.save(existingCourse);

        auditLogService.record(
                "COURSE_UPDATED",
                "Course",
                savedCourse.getId(),
                "title \"" + previousTitle + "\" -> \""
                        + savedCourse.getTitle() + "\"");

        return savedCourse;
    }

    @Override
    public Course publishCourse(Long id) {
        Course existingCourse = getCourseById(id);

        CourseStatus previousStatus = existingCourse.getStatus();

        existingCourse.setStatus(CourseStatus.PUBLISHED);

        if (existingCourse.getPublishedAt() == null) {
            existingCourse.setPublishedAt(LocalDateTime.now());
        }

        Course publishedCourse =
                courseRepository.save(existingCourse);

        auditLogService.record(
                "COURSE_PUBLISHED",
                "Course",
                publishedCourse.getId(),
                "status " + previousStatus + " -> "
                        + CourseStatus.PUBLISHED);

        return publishedCourse;
    }

    @Override
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);

        String details = "title=" + course.getTitle()
                + ", status=" + course.getStatus();

        courseRepository.delete(course);

        auditLogService.record(
                "COURSE_DELETED",
                "Course",
                id,
                details);
    }
}