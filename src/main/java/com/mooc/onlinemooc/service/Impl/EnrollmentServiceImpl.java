package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.AdminEnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentRequest;
import com.mooc.onlinemooc.dto.EnrollmentResponse;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CoursePrerequisite;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.Notification;
import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderStatus;
import com.mooc.onlinemooc.entity.PaymentStatus;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CoursePrerequisiteRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.OrderItemRepository;
import com.mooc.onlinemooc.repository.OrderRepository;
import com.mooc.onlinemooc.repository.PaymentRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.EmailService;
import com.mooc.onlinemooc.service.EnrollmentService;
import com.mooc.onlinemooc.service.NotificationService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    // A seat in an active or a finished course satisfies a prerequisite
    private static final Set<EnrollmentStatus> SEAT_HOLDING_STATUSES =
            EnumSet.of(
                    EnrollmentStatus.ACTIVE,
                    EnrollmentStatus.COMPLETED);

    // The audit details column holds 1000 characters, so a note is capped
    private static final int MAX_NOTE_LENGTH = 200;

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CoursePrerequisiteRepository
            coursePrerequisiteRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    public EnrollmentServiceImpl(
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            CoursePrerequisiteRepository coursePrerequisiteRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PaymentRepository paymentRepository,
            NotificationService notificationService,
            EmailService emailService,
            AuditLogService auditLogService) {

        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.coursePrerequisiteRepository =
                coursePrerequisiteRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponse getEnrollmentById(Long id) {
        return toResponse(getEnrollment(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EnrollmentResponse> searchEnrollments(
            Long studentId,
            Long courseId,
            EnrollmentStatus status,
            Pageable pageable) {

        return enrollmentRepository
                .search(studentId, courseId, status, pageable)
                .map(this::toResponse);
    }

    @Override
    public EnrollmentResponse enrollStudent(EnrollmentRequest request) {
        if (request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A course id is required");
        }

        // 1. the student is the signed-in account, never a body field
        User student = currentStudent();

        Course course = getCourse(request.courseId());

        // 2. a seat only exists for a course that is live
        requirePublished(course);

        // 3. every required prerequisite has to be held already
        requirePrerequisitesMet(student, course);

        // 4. one seat per student and course, also guarded by the unique
        // constraint on the table
        requireNotEnrolled(student, course);

        // 5. a paid course needs a paid order that actually contains it
        requireSuccessfulPayment(student, course, request.orderId());

        // 6. and 7. the seat itself, then the confirmation
        Enrollment savedEnrollment = createEnrollment(student, course);

        auditLogService.record(
                "STUDENT_ENROLLED",
                "Enrollment",
                savedEnrollment.getId(),
                detailsOf(savedEnrollment));

        confirm(savedEnrollment);

        return toResponse(savedEnrollment);
    }

    @Override
    public EnrollmentResponse enrollStudentManually(
            AdminEnrollmentRequest request) {
        if (request.studentId() == null || request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A student id and a course id are required");
        }

        User student = getUser(request.studentId());
        Course course = getCourse(request.courseId());

        // An administrator grants the seat on purpose, so the prerequisite
        // and the checkout gates are skipped; the course still has to be
        // live and the seat still has to be unique
        requirePublished(course);
        requireNotEnrolled(student, course);

        Enrollment savedEnrollment = createEnrollment(student, course);

        auditLogService.record(
                "MANUAL_ENROLLMENT_CREATED",
                "Enrollment",
                savedEnrollment.getId(),
                detailsOf(savedEnrollment) + noteSuffix(request.note()));

        confirm(savedEnrollment);

        return toResponse(savedEnrollment);
    }

    @Override
    public void cancelEnrollment(Long id) {
        Enrollment enrollment = getEnrollment(id);

        String details = detailsOf(enrollment);

        enrollmentRepository.delete(enrollment);

        auditLogService.record(
                "ENROLLMENT_CANCELLED",
                "Enrollment",
                id,
                details);
    }

    // Steps two to five already ran by the time this is called
    private Enrollment createEnrollment(User student, Course course) {
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        return enrollmentRepository.save(enrollment);
    }

    private void requirePublished(Course course) {
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new ConflictException(
                    "Course is not published: " + course.getId());
        }
    }

    // A required prerequisite is satisfied by an active or a completed seat
    // in that course; a recommended one never blocks the enrollment
    private void requirePrerequisitesMet(User student, Course course) {
        List<String> missing = coursePrerequisiteRepository
                .findByCourseIdAndRequiredTrue(course.getId())
                .stream()
                .map(CoursePrerequisite::getPrerequisiteCourse)
                .filter(prerequisite -> !enrollmentRepository
                        .existsByUserIdAndCourseIdAndStatusIn(
                                student.getId(),
                                prerequisite.getId(),
                                SEAT_HOLDING_STATUSES))
                .map(Course::getTitle)
                .toList();

        if (!missing.isEmpty()) {
            throw new ConflictException(
                    "The prerequisites are not met: "
                            + String.join(", ", missing));
        }
    }

    private void requireNotEnrolled(User student, Course course) {
        if (enrollmentRepository.existsByUserIdAndCourseId(
                student.getId(),
                course.getId())) {
            throw new ConflictException(
                    "The student is already enrolled in the course: "
                            + course.getId());
        }
    }

    // A free course needs nothing; a paid one needs an order of the same
    // student that holds the course and carries a completed payment
    private void requireSuccessfulPayment(
            User student,
            Course course,
            Long orderId) {

        if (course.getPrice() == null
                || course.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "An order id is required for the paid course: "
                            + course.getId());
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException(
                        "Order not found: " + orderId));

        if (!student.getId().equals(order.getStudent().getId())) {
            throw new ConflictException(
                    "The order belongs to another student: " + orderId);
        }

        if (order.getStatus() != OrderStatus.PAID) {
            throw new ConflictException(
                    "The order is not paid: " + orderId);
        }

        if (!orderItemRepository.existsByOrderIdAndCourseId(
                orderId,
                course.getId())) {
            throw new ConflictException(
                    "The order does not contain the course: "
                            + course.getId());
        }

        if (!paymentRepository.existsByOrderIdAndStatus(
                orderId,
                PaymentStatus.COMPLETED)) {
            throw new ConflictException(
                    "The order has no completed payment: " + orderId);
        }
    }

    // The student hears about the seat in the app and by mail
    private void confirm(Enrollment enrollment) {
        User student = enrollment.getUser();
        Course course = enrollment.getCourse();

        Notification notification = new Notification();
        notification.setUser(student);
        notification.setTitle("Enrollment confirmed");
        notification.setMessage("You are enrolled in \""
                + course.getTitle() + "\".");
        notification.setNotificationType("ENROLLMENT");

        notificationService.createNotification(notification);

        emailService.sendEnrollmentConfirmation(
                student.getEmail(),
                student.getFullName(),
                course.getTitle());
    }

    // The acting account comes from the security context; SecurityConfig
    // already rejected a request without one
    private User currentStudent() {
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

    private String detailsOf(Enrollment enrollment) {
        return "student=" + enrollment.getUser().getId()
                + ", course=" + enrollment.getCourse().getId()
                + ", status=" + enrollment.getStatus();
    }

    // Only an administrator can supply a note, and only the first 200
    // characters of it reach the audit row
    private String noteSuffix(String note) {
        if (note == null || note.isBlank()) {
            return "";
        }

        String trimmed = note.trim();

        if (trimmed.length() > MAX_NOTE_LENGTH) {
            trimmed = trimmed.substring(0, MAX_NOTE_LENGTH);
        }

        return ", note=" + trimmed;
    }

    private Enrollment getEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Enrollment not found: " + id));
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + id));
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + id));
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getUser().getId(),
                enrollment.getUser().getFullName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt(),
                enrollment.getCompletedAt());
    }
}
