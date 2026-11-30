package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Assignment;

import java.util.List;

public interface AssignmentService {

    Assignment getAssignmentById(Long id);

    List<Assignment> getAllAssignments();

    List<Assignment> getAssignmentsByCourse(Long courseId);

    Assignment createAssignment(Assignment assignment);

    Assignment updateAssignment(
            Long id,
            Assignment updatedAssignment);

    void deleteAssignment(Long id);
}
