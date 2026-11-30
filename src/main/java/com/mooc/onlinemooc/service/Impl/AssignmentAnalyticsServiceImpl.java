package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.AssignmentAnalyticsResponse;
import com.mooc.onlinemooc.entity.Assignment;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.Submission;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.AssignmentAttemptRepository;
import com.mooc.onlinemooc.repository.AssignmentRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.SubmissionRepository;
import com.mooc.onlinemooc.service.AssignmentAnalyticsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Reads the hand-ins of an assignment and reports them: the share of the class
 * that handed in, the share that arrived late, and how the marked work is
 * spread. Nothing here writes.
 */
@Service
@Transactional
public class AssignmentAnalyticsServiceImpl
        implements AssignmentAnalyticsService {

    // A cancelled or refunded seat is no longer expected to hand work in
    private static final Set<EnrollmentStatus> SEAT_HOLDING_STATUSES =
            EnumSet.of(
                    EnrollmentStatus.ACTIVE,
                    EnrollmentStatus.COMPLETED);

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private static final BigDecimal ZERO_RATE = BigDecimal.ZERO
            .setScale(2, RoundingMode.HALF_UP);

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentAttemptRepository assignmentAttemptRepository;

    public AssignmentAnalyticsServiceImpl(
            AssignmentRepository assignmentRepository,
            CourseRepository courseRepository,
            SubmissionRepository submissionRepository,
            EnrollmentRepository enrollmentRepository,
            AssignmentAttemptRepository assignmentAttemptRepository) {

        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.submissionRepository = submissionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentAttemptRepository = assignmentAttemptRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentAnalyticsResponse getAssignmentAnalytics(
            Long assignmentId) {
        return analyse(getAssignment(assignmentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentAnalyticsResponse> getCourseAnalytics(
            Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + courseId));

        return assignmentRepository.findByCourseId(course.getId())
                .stream()
                .map(this::analyse)
                .toList();
    }

    private AssignmentAnalyticsResponse analyse(Assignment assignment) {

        Long assignmentId = assignment.getId();
        Long courseId = assignment.getCourse().getId();

        List<Submission> submissions =
                submissionRepository.findByAssignmentId(assignmentId);

        long enrolled = enrollmentRepository
                .countByCourseIdAndStatusIn(
                        courseId,
                        SEAT_HOLDING_STATUSES);

        // One student handing in twice only fills one seat
        long submittedStudents = submissions.stream()
                .map(submission -> submission.getStudent().getId())
                .distinct()
                .count();

        long lateSubmissions = submissions.stream()
                .filter(this::isLate)
                .count();

        List<BigDecimal> grades = submissions.stream()
                .map(Submission::getGrade)
                .filter(Objects::nonNull)
                .toList();

        long gradedSubmissions = grades.size();

        return new AssignmentAnalyticsResponse(
                assignmentId,
                assignment.getTitle(),
                courseId,
                assignment.getDueAt(),
                assignment.getMaximumMarks(),
                enrolled,
                submittedStudents,
                submissions.size(),
                assignmentAttemptRepository.countByAssignmentId(
                        assignmentId),
                lateSubmissions,
                gradedSubmissions,
                submissions.size() - gradedSubmissions,
                average(grades),
                grades.stream().max(Comparator.naturalOrder())
                        .orElse(null),
                grades.stream().min(Comparator.naturalOrder())
                        .orElse(null),
                percentageOf(submittedStudents, enrolled));
    }

    // The stored flag is the policy's own answer, so it wins even when it
    // says on time; only a row written before the flag existed falls back to
    // its own clock
    private boolean isLate(Submission submission) {

        if (submission.getLate() != null) {
            return submission.getLate();
        }

        LocalDateTime dueAt = submission.getAssignment().getDueAt();

        return dueAt != null
                && submission.getSubmittedAt() != null
                && submission.getSubmittedAt().isAfter(dueAt);
    }

    private BigDecimal average(List<BigDecimal> grades) {

        if (grades.isEmpty()) {
            return null;
        }

        BigDecimal total = grades.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(grades.size()),
                2,
                RoundingMode.HALF_UP);
    }

    // An empty class is reported as nothing handed in, not as a division by
    // zero
    private BigDecimal percentageOf(long part, long whole) {

        if (whole <= 0) {
            return ZERO_RATE;
        }

        return BigDecimal.valueOf(part)
                .multiply(HUNDRED)
                .divide(
                        BigDecimal.valueOf(whole),
                        2,
                        RoundingMode.HALF_UP);
    }

    private Assignment getAssignment(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException(
                        "Assignment not found: " + assignmentId));
    }
}
