package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Assignment;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.Notification;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.repository.AssignmentRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.SubmissionRepository;
import com.mooc.onlinemooc.service.AssignmentReminderService;
import com.mooc.onlinemooc.service.NotificationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The nudge before a deadline. Only live seats are reminded, an existing
 * hand-in silences the reminder for that student, and the notification lands
 * in the same table the rest of the in-app messages use.
 */
@Service
@Transactional
public class AssignmentReminderServiceImpl
        implements AssignmentReminderService {

    private static final Logger log =
            LoggerFactory.getLogger(AssignmentReminderServiceImpl.class);

    // Matches the value the notification module uses for its own type column
    private static final String NOTIFICATION_TYPE = "ASSIGNMENT_REMINDER";

    // The title column holds 200 characters and this one is fixed text
    private static final String REMINDER_TITLE = "Assignment due soon";

    private final AssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final NotificationService notificationService;

    private final long windowHours;

    public AssignmentReminderServiceImpl(
            AssignmentRepository assignmentRepository,
            EnrollmentRepository enrollmentRepository,
            SubmissionRepository submissionRepository,
            NotificationService notificationService,
            @Value("${app.assignment.reminder.window-hours:24}")
            long windowHours) {

        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.notificationService = notificationService;
        this.windowHours = windowHours;
    }

    // The daily run; the cron is a configuration knob so a deployment can
    // move it next to its own quiet hours
    @Override
    @Scheduled(cron = "${app.assignment.reminder.cron:0 0 8 * * *}")
    public int sendDueSoonReminders() {
        return sendDueSoonReminders((int) windowHours);
    }

    @Override
    public int sendDueSoonReminders(int withinHours) {

        if (withinHours <= 0) {
            throw new IllegalArgumentException(
                    "The reminder window must be a positive number "
                            + "of hours");
        }

        LocalDateTime now = LocalDateTime.now();

        List<Assignment> dueSoon = assignmentRepository
                .findByDueAtBetweenOrderByDueAtAsc(
                        now,
                        now.plusHours(withinHours));

        int sent = 0;

        for (Assignment assignment : dueSoon) {
            sent += remindStudentsOf(assignment);
        }

        log.info("Assignment reminders written: {}, window={}h, now={}",
                sent,
                withinHours,
                now);

        return sent;
    }

    // A seat in the course is what makes the deadline the student's business
    private int remindStudentsOf(Assignment assignment) {

        List<Enrollment> seats = enrollmentRepository.findByCourseId(
                assignment.getCourse().getId());

        int sent = 0;

        for (Enrollment seat : seats) {

            if (seat.getStatus() != EnrollmentStatus.ACTIVE) {
                continue;
            }

            User student = seat.getUser();

            if (submissionRepository.existsByAssignmentIdAndStudentId(
                    assignment.getId(),
                    student.getId())) {
                continue;
            }

            Notification notification = new Notification();
            notification.setUser(student);
            notification.setTitle(REMINDER_TITLE);
            notification.setMessage("\""
                    + assignment.getTitle()
                    + "\" in "
                    + assignment.getCourse().getTitle()
                    + " is due at "
                    + assignment.getDueAt()
                    + ". Hand your work in before then.");
            notification.setNotificationType(NOTIFICATION_TYPE);

            notificationService.createNotification(notification);

            sent++;
        }

        return sent;
    }
}
