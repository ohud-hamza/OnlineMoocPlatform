package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Assignment;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.AssignmentRepository;
import com.mooc.onlinemooc.service.AssignmentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;

    public AssignmentServiceImpl(
            AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Assignment not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Assignment> getAssignmentsByCourse(Long courseId) {
        return assignmentRepository.findByCourseId(courseId);
    }

    @Override
    public Assignment createAssignment(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    @Override
    public Assignment updateAssignment(
            Long id,
            Assignment updatedAssignment) {
        Assignment existingAssignment = getAssignmentById(id);

        existingAssignment.setTitle(updatedAssignment.getTitle());
        existingAssignment.setInstructions(
                updatedAssignment.getInstructions());
        existingAssignment.setDueAt(updatedAssignment.getDueAt());
        existingAssignment.setMaximumMarks(
                updatedAssignment.getMaximumMarks());

        return assignmentRepository.save(existingAssignment);
    }

    @Override
    public void deleteAssignment(Long id) {
        Assignment assignment = getAssignmentById(id);
        assignmentRepository.delete(assignment);
    }
}
