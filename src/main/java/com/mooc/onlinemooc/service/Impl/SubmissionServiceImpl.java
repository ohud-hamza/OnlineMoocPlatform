package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.SubmissionGradeRequest;
import com.mooc.onlinemooc.dto.SubmissionRequest;
import com.mooc.onlinemooc.entity.Assignment;
import com.mooc.onlinemooc.entity.AssignmentAttempt;
import com.mooc.onlinemooc.entity.AssignmentAttemptStatus;
import com.mooc.onlinemooc.entity.Submission;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.AssignmentAttemptRepository;
import com.mooc.onlinemooc.repository.AssignmentRepository;
import com.mooc.onlinemooc.repository.SubmissionRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.SubmissionService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentAttemptRepository assignmentAttemptRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    // A hand-in that crosses the due date by less than this is still on time
    private final long graceSeconds;

    // Whether the platform accepts work after the deadline at all
    private final boolean allowLate;

    public SubmissionServiceImpl(
            SubmissionRepository submissionRepository,
            AssignmentRepository assignmentRepository,
            AssignmentAttemptRepository assignmentAttemptRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            @Value("${app.assignment.submission.grace-seconds:30}")
            long graceSeconds,
            @Value("${app.assignment.submission.allow-late:false}")
            boolean allowLate) {

        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.assignmentAttemptRepository = assignmentAttemptRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.graceSeconds = graceSeconds;
        this.allowLate = allowLate;
    }

    // A student may read a single hand-in only when it is their own; teaching
    // staff and the administrator read any. Marking and deleting use the same
    // lookup, and both are staff paths, so the check never gets in their way
    @Override
    @Transactional(readOnly = true)
    public Submission getSubmissionById(Long id) {

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Submission not found: " + id));

        User actor = currentUser();

        if (actor.getRole() == UserRole.STUDENT
                && !submission.getStudent().getId().equals(actor.getId())) {
            throw new AccessDeniedException(
                    "A student can only read their own submission");
        }

        return submission;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByAssignment(
            Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByStudent(Long studentId) {

        User actor = currentUser();

        // A student reads their own hand-ins only; teaching staff and the
        // administrator see the class
        if (actor.getRole() == UserRole.STUDENT
                && !actor.getId().equals(studentId)) {
            throw new AccessDeniedException(
                    "A student can only read their own submissions");
        }

        return submissionRepository.findByStudentId(studentId);
    }

    // Hand in an assignment as the signed-in student. The student, the
    // hand-in time and the late flag are decided here, and the deadline is
    // checked against the late-submission policy of the platform
    @Override
    public Submission submitAssignment(SubmissionRequest request) {

        if (request == null || request.assignmentId() == null) {
            throw new IllegalArgumentException(
                    "An assignment id is required");
        }

        if (isBlank(request.submissionText())
                && isBlank(request.fileUrl())) {
            throw new IllegalArgumentException(
                    "A hand-in needs submission text or a file");
        }

        Assignment assignment = getAssignment(request.assignmentId());

        // 1. the student is the signed-in account, never a body field
        User student = currentUser();

        // 2. the server clock decides whether this is late, not the client
        LocalDateTime submittedAt = LocalDateTime.now();
        boolean late = isAfterDeadline(assignment, submittedAt);

        if (late && !allowLate) {
            throw new ConflictException(
                    "The deadline has passed for assignment "
                            + assignment.getId()
                            + ", dueAt=" + assignment.getDueAt());
        }

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setFileUrl(request.fileUrl());
        submission.setSubmissionText(request.submissionText());
        submission.setSubmittedAt(submittedAt);
        submission.setLate(late);

        Submission savedSubmission =
                submissionRepository.save(submission);

        AssignmentAttempt attempt = recordAttempt(savedSubmission, late);

        auditLogService.record(
                "ASSIGNMENT_SUBMITTED",
                "Submission",
                savedSubmission.getId(),
                "assignment=" + assignment.getId()
                        + ", student=" + student.getId()
                        + ", attempt=" + attempt.getAttemptNumber()
                        + ", late=" + late
                        + ", submittedAt="
                        + savedSubmission.getSubmittedAt());

        return savedSubmission;
    }

    // Mark a submission. The marker is the signed-in account, the mark has to
    // fit what the assignment is worth, and the attempt it came from follows
    @Override
    public Submission gradeSubmission(
            Long id,
            SubmissionGradeRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "A grade request is required");
        }

        Submission existingSubmission = getSubmissionById(id);

        BigDecimal previousGrade = existingSubmission.getGrade();

        if (request.grade() != null) {
            requireGradeWithinMarks(
                    existingSubmission,
                    request.grade());

            existingSubmission.setGrade(request.grade());
        }

        existingSubmission.setFeedback(request.feedback());

        // The marker and the marking time are never taken from the body
        existingSubmission.setGradedBy(currentUser());
        existingSubmission.setGradedAt(LocalDateTime.now());

        Submission savedSubmission =
                submissionRepository.save(existingSubmission);

        markAttemptGraded(savedSubmission);

        Long gradedById = savedSubmission.getGradedBy() == null
                ? null
                : savedSubmission.getGradedBy().getId();

        auditLogService.record(
                "SUBMISSION_GRADED",
                "Submission",
                savedSubmission.getId(),
                "assignment="
                        + savedSubmission.getAssignment().getId()
                        + ", student="
                        + savedSubmission.getStudent().getId()
                        + ", grade " + previousGrade + " -> "
                        + savedSubmission.getGrade()
                        + ", gradedBy=" + gradedById);

        return savedSubmission;
    }

    @Override
    public void deleteSubmission(Long id) {
        Submission submission = getSubmissionById(id);

        String details = "assignment="
                + submission.getAssignment().getId()
                + ", student="
                + submission.getStudent().getId()
                + ", grade=" + submission.getGrade();

        // The attempt records the hand-in and outlives the work itself, so
        // its reference is cleared before the row goes; without this the
        // attempt's foreign key blocks the delete
        assignmentAttemptRepository.findBySubmissionId(id)
                .forEach(attempt -> attempt.setSubmission(null));

        assignmentAttemptRepository.flush();

        submissionRepository.delete(submission);

        auditLogService.record(
                "SUBMISSION_DELETED",
                "Submission",
                id,
                details);
    }

    // The attempt number counts the hand-ins of this student for this
    // assignment, so a resubmission reads as another attempt
    private AssignmentAttempt recordAttempt(
            Submission submission,
            boolean late) {

        AssignmentAttempt attempt = new AssignmentAttempt();
        attempt.setAssignment(submission.getAssignment());
        attempt.setStudent(submission.getStudent());
        attempt.setAttemptNumber(((int) assignmentAttemptRepository
                .countByAssignmentIdAndStudentId(
                        submission.getAssignment().getId(),
                        submission.getStudent().getId())) + 1);
        attempt.setStatus(AssignmentAttemptStatus.SUBMITTED);
        attempt.setLate(late);
        attempt.setSubmission(submission);

        return assignmentAttemptRepository.save(attempt);
    }

    // The attempt behind a graded submission is no longer waiting; feedback
    // without a mark leaves it in the queue
    private void markAttemptGraded(Submission submission) {

        if (submission.getGrade() == null) {
            return;
        }

        assignmentAttemptRepository.findFirstBySubmissionId(
                        submission.getId())
                .ifPresent(attempt -> {
                    attempt.setStatus(AssignmentAttemptStatus.GRADED);
                    assignmentAttemptRepository.save(attempt);
                });
    }

    // A hand-in is late once it is past the due date and the grace period
    private boolean isAfterDeadline(
            Assignment assignment,
            LocalDateTime submittedAt) {

        LocalDateTime dueAt = assignment.getDueAt();

        return dueAt != null
                && submittedAt.isAfter(
                        dueAt.plusSeconds(graceSeconds));
    }

    private void requireGradeWithinMarks(
            Submission submission,
            BigDecimal grade) {

        if (grade.signum() < 0) {
            throw new IllegalArgumentException(
                    "A grade cannot be negative");
        }

        BigDecimal maximumMarks =
                submission.getAssignment().getMaximumMarks();

        if (maximumMarks != null
                && grade.compareTo(maximumMarks) > 0) {
            throw new IllegalArgumentException(
                    "The grade " + grade
                            + " exceeds the maximum marks "
                            + maximumMarks);
        }
    }

    // The acting account comes from the security context; SecurityConfig
    // already rejected a request without one
    private User currentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("No signed-in account");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + email));
    }

    // Read with a row lock, and read before anything else in the hand-in, so
    // the attempt count that follows cannot race another hand-in of the same
    // assignment
    private Assignment getAssignment(Long id) {
        return assignmentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException(
                        "Assignment not found: " + id));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
