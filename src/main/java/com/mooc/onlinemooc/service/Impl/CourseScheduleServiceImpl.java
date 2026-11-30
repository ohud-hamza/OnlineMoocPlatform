package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.CourseScheduleRequest;
import com.mooc.onlinemooc.dto.CourseScheduleResponse;
import com.mooc.onlinemooc.dto.CourseScheduleUpdateRequest;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseSchedule;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.CourseScheduleRepository;
import com.mooc.onlinemooc.service.CourseScheduleService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CourseScheduleServiceImpl
        implements CourseScheduleService {

    private final CourseScheduleRepository courseScheduleRepository;
    private final CourseRepository courseRepository;

    public CourseScheduleServiceImpl(
            CourseScheduleRepository courseScheduleRepository,
            CourseRepository courseRepository) {
        this.courseScheduleRepository = courseScheduleRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseScheduleResponse getScheduleById(Long id) {
        return toResponse(getSchedule(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseScheduleResponse> getSchedulesByCourse(
            Long courseId) {
        return courseScheduleRepository
                .findByCourseIdOrderByStartAtAsc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseScheduleResponse> getUpcomingSchedules(
            Long courseId) {
        return courseScheduleRepository
                .findByCourseIdAndStartAtAfterOrderByStartAtAsc(
                        courseId,
                        LocalDateTime.now())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CourseScheduleResponse createSchedule(
            CourseScheduleRequest request) {
        if (request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A course id is required");
        }

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + request.courseId()));

        if (request.startAt() == null || request.endAt() == null) {
            throw new IllegalArgumentException(
                    "A start and an end time are required");
        }

        requireEndAfterStart(request.startAt(), request.endAt());

        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourse(course);
        schedule.setTitle(requireText(request.title(), "title"));
        schedule.setStartAt(request.startAt());
        schedule.setEndAt(request.endAt());
        schedule.setTimezone(resolveTimezone(request.timezone()));
        schedule.setLocation(request.location());
        schedule.setMeetingUrl(request.meetingUrl());
        schedule.setCapacity(resolveCapacity(request.capacity()));

        return toResponse(courseScheduleRepository.save(schedule));
    }

    @Override
    public CourseScheduleResponse updateSchedule(
            Long id,
            CourseScheduleUpdateRequest request) {
        if (request.isEmpty()) {
            throw new IllegalArgumentException(
                    "No schedule field to update");
        }

        CourseSchedule schedule = getSchedule(id);

        if (request.title() != null) {
            schedule.setTitle(
                    requireText(request.title(), "title"));
        }

        if (request.startAt() != null) {
            schedule.setStartAt(request.startAt());
        }

        if (request.endAt() != null) {
            schedule.setEndAt(request.endAt());
        }

        requireEndAfterStart(schedule.getStartAt(), schedule.getEndAt());

        if (request.timezone() != null) {
            schedule.setTimezone(
                    requireText(request.timezone(), "timezone"));
        }

        if (request.location() != null) {
            schedule.setLocation(request.location());
        }

        if (request.meetingUrl() != null) {
            schedule.setMeetingUrl(request.meetingUrl());
        }

        if (request.capacity() != null) {
            schedule.setCapacity(
                    resolveCapacity(request.capacity()));
        }

        return toResponse(courseScheduleRepository.save(schedule));
    }

    @Override
    public void deleteSchedule(Long id) {
        courseScheduleRepository.delete(getSchedule(id));
    }

    private CourseSchedule getSchedule(Long id) {
        return courseScheduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Course schedule not found: " + id));
    }

    private CourseScheduleResponse toResponse(CourseSchedule schedule) {
        return new CourseScheduleResponse(
                schedule.getId(),
                schedule.getCourse().getId(),
                schedule.getCourse().getTitle(),
                schedule.getTitle(),
                schedule.getStartAt(),
                schedule.getEndAt(),
                schedule.getTimezone(),
                schedule.getLocation(),
                schedule.getMeetingUrl(),
                schedule.getCapacity(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt());
    }

    private void requireEndAfterStart(
            LocalDateTime startAt,
            LocalDateTime endAt) {
        if (!endAt.isAfter(startAt)) {
            throw new IllegalArgumentException(
                    "The end time must be after the start time");
        }
    }

    private String resolveTimezone(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return "UTC";
        }

        return timezone.trim();
    }

    private Integer resolveCapacity(Integer capacity) {
        if (capacity != null && capacity < 1) {
            throw new IllegalArgumentException(
                    "The capacity must be positive");
        }

        return capacity;
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "The " + field + " is required");
        }

        return value.trim();
    }
}
