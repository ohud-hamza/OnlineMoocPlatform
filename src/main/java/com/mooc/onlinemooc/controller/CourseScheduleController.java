package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.CourseScheduleRequest;
import com.mooc.onlinemooc.dto.CourseScheduleResponse;
import com.mooc.onlinemooc.dto.CourseScheduleUpdateRequest;
import com.mooc.onlinemooc.service.CourseScheduleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course-schedules")
public class CourseScheduleController {

    private final CourseScheduleService courseScheduleService;

    public CourseScheduleController(
            CourseScheduleService courseScheduleService) {
        this.courseScheduleService = courseScheduleService;
    }

    // Get schedule by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseScheduleResponse> getScheduleById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                courseScheduleService.getScheduleById(id));
    }

    // Get the sessions of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<CourseScheduleResponse>> getSchedulesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                courseScheduleService.getSchedulesByCourse(courseId));
    }

    // Get the sessions of a course that have not started yet
    @GetMapping("/course/{courseId}/upcoming")
    public ResponseEntity<List<CourseScheduleResponse>> getUpcomingSchedules(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                courseScheduleService.getUpcomingSchedules(courseId));
    }

    // Schedule a session for a course
    @PostMapping
    public ResponseEntity<CourseScheduleResponse> createSchedule(
            @RequestBody CourseScheduleRequest request) {
        CourseScheduleResponse createdSchedule =
                courseScheduleService.createSchedule(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdSchedule);
    }

    // Update a scheduled session
    @PutMapping("/{id}")
    public ResponseEntity<CourseScheduleResponse> updateSchedule(
            @PathVariable Long id,
            @RequestBody CourseScheduleUpdateRequest request) {
        return ResponseEntity.ok(
                courseScheduleService.updateSchedule(id, request));
    }

    // Delete a scheduled session
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable Long id) {
        courseScheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
