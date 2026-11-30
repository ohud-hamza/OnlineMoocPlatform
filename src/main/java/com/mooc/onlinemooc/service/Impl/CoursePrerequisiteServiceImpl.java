package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.CoursePrerequisiteRequest;
import com.mooc.onlinemooc.dto.CoursePrerequisiteResponse;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CoursePrerequisite;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CoursePrerequisiteRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.service.CoursePrerequisiteService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CoursePrerequisiteServiceImpl
        implements CoursePrerequisiteService {

    private final CoursePrerequisiteRepository
            coursePrerequisiteRepository;
    private final CourseRepository courseRepository;

    public CoursePrerequisiteServiceImpl(
            CoursePrerequisiteRepository coursePrerequisiteRepository,
            CourseRepository courseRepository) {
        this.coursePrerequisiteRepository =
                coursePrerequisiteRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CoursePrerequisiteResponse getPrerequisiteById(Long id) {
        return toResponse(getCoursePrerequisite(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoursePrerequisiteResponse> getPrerequisitesByCourse(
            Long courseId) {
        return coursePrerequisiteRepository
                .findByCourseIdOrderByRequiredDesc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CoursePrerequisiteResponse addPrerequisite(
            CoursePrerequisiteRequest request) {
        if (request.courseId() == null
                || request.prerequisiteCourseId() == null) {
            throw new IllegalArgumentException(
                    "A course id and a prerequisite course id "
                            + "are required");
        }

        if (request.courseId().equals(request.prerequisiteCourseId())) {
            throw new IllegalArgumentException(
                    "A course cannot be a prerequisite of itself");
        }

        Course course = getCourse(request.courseId());
        Course prerequisiteCourse =
                getCourse(request.prerequisiteCourseId());

        if (coursePrerequisiteRepository
                .existsByCourseIdAndPrerequisiteCourseId(
                        request.courseId(),
                        request.prerequisiteCourseId())) {
            throw new ConflictException(
                    "The prerequisite already exists: "
                            + request.prerequisiteCourseId());
        }

        if (wouldCreateCycle(
                request.courseId(),
                request.prerequisiteCourseId())) {
            throw new ConflictException(
                    "The prerequisite would create a cycle: "
                            + request.courseId() + " -> "
                            + request.prerequisiteCourseId());
        }

        CoursePrerequisite prerequisite = new CoursePrerequisite();
        prerequisite.setCourse(course);
        prerequisite.setPrerequisiteCourse(prerequisiteCourse);

        if (request.required() != null) {
            prerequisite.setRequired(request.required());
        }

        return toResponse(
                coursePrerequisiteRepository.save(prerequisite));
    }

    @Override
    public void removePrerequisite(Long id) {
        coursePrerequisiteRepository.delete(
                getCoursePrerequisite(id));
    }

    // A required course cannot depend on a course that already depends on
    // it, directly or through a longer chain
    private boolean wouldCreateCycle(
            Long courseId,
            Long prerequisiteCourseId) {
        Deque<Long> pending = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();

        pending.addLast(prerequisiteCourseId);

        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();

            if (current.equals(courseId)) {
                return true;
            }

            if (!visited.add(current)) {
                continue;
            }

            for (CoursePrerequisite prerequisite :
                    coursePrerequisiteRepository
                            .findByCourseIdOrderByRequiredDesc(current)) {
                pending.addLast(
                        prerequisite.getPrerequisiteCourse().getId());
            }
        }

        return false;
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + id));
    }

    private CoursePrerequisite getCoursePrerequisite(Long id) {
        return coursePrerequisiteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Course prerequisite not found: " + id));
    }

    private CoursePrerequisiteResponse toResponse(
            CoursePrerequisite prerequisite) {
        return new CoursePrerequisiteResponse(
                prerequisite.getId(),
                prerequisite.getCourse().getId(),
                prerequisite.getCourse().getTitle(),
                prerequisite.getPrerequisiteCourse().getId(),
                prerequisite.getPrerequisiteCourse().getTitle(),
                prerequisite.isRequired());
    }
}
