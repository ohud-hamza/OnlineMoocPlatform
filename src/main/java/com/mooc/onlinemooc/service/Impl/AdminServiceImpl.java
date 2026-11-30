package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.InstructorCommissionUpdateRequest;
import com.mooc.onlinemooc.dto.InstructorSettingsUpdateRequest;
import com.mooc.onlinemooc.entity.InstructorSettings;
import com.mooc.onlinemooc.entity.LoginActivity;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.InstructorSettingsRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AdminService;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.LoginActivityService;
import com.mooc.onlinemooc.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private static final Logger log =
            LoggerFactory.getLogger(AdminServiceImpl.class);

    private static final BigDecimal MIN_COMMISSION_RATE = BigDecimal.ZERO;

    private static final BigDecimal MAX_COMMISSION_RATE =
            new BigDecimal("100");

    private static final int MAX_COMMISSION_SCALE = 2;

    private static final int MAX_TIMEZONE_LENGTH = 60;

    private static final String CURRENCY_PATTERN = "[A-Za-z]{3}";

    private static final int DEFAULT_PAGE_SIZE = 20;

    private static final int MAX_PAGE_SIZE = 100;

    private static final Sort DEFAULT_SORT =
            Sort.by(Sort.Direction.DESC, "id");

    private final UserRepository userRepository;

    private final UserService userService;

    private final InstructorSettingsRepository instructorSettingsRepository;

    private final LoginActivityService loginActivityService;

    private final AuditLogService auditLogService;

    public AdminServiceImpl(
            UserRepository userRepository,
            UserService userService,
            InstructorSettingsRepository instructorSettingsRepository,
            LoginActivityService loginActivityService,
            AuditLogService auditLogService) {

        this.userRepository = userRepository;
        this.userService = userService;
        this.instructorSettingsRepository = instructorSettingsRepository;
        this.loginActivityService = loginActivityService;
        this.auditLogService = auditLogService;
    }

    // Every view of the directory leaves one row, filters and page included,
    // so the trail shows who read the account list and which slice of it. The
    // method is deliberately not read-only: a read-only transaction runs
    // Hibernate with FlushMode.MANUAL, which would drop the audit insert
    // without failing
    @Override
    @Transactional
    public Page<User> searchUsers(
            UserStatus status,
            UserRole role,
            LocalDate registeredFrom,
            LocalDate registeredTo,
            Pageable pageable) {

        if (registeredFrom != null
                && registeredTo != null
                && registeredFrom.isAfter(registeredTo)) {

            throw new IllegalArgumentException(
                    "registeredFrom must not be after registeredTo");
        }

        // The range is written in whole days while createdAt is a timestamp,
        // so the end date is turned into the first instant of the day after
        // it and compared with a strict "before"
        LocalDateTime from = registeredFrom == null
                ? null
                : registeredFrom.atStartOfDay();

        LocalDateTime until = registeredTo == null
                ? null
                : registeredTo.plusDays(1).atStartOfDay();

        Page<User> users = userRepository.search(
                status,
                role,
                from,
                until,
                resolvePageable(pageable));

        // The view has no single subject, so entityId stays empty and the
        // details carry what was asked for instead
        auditLogService.record(
                "USER_DIRECTORY_VIEWED",
                "User",
                null,
                "status=" + status
                        + ", role=" + role
                        + ", registeredFrom=" + registeredFrom
                        + ", registeredTo=" + registeredTo
                        + ", page=" + users.getNumber()
                        + ", size=" + users.getSize()
                        + ", total=" + users.getTotalElements()
                        + ", by=" + currentAdminEmail());

        return users;
    }

    // The guard, the token revocation and the audit row all live in the user
    // module, so /users and /admin share one implementation and one entry per
    // action instead of writing the transition twice
    @Override
    public User disableUser(Long userId) {
        return userService.disableUser(userId, currentAdminEmail());
    }

    @Override
    public User enableUser(Long userId) {
        return userService.enableUser(userId, currentAdminEmail());
    }

    @Override
    public List<LoginActivity> getLoginHistory(Long userId) {
        User user = userRepository.findById(userId)
                .filter(candidate -> !candidate.isDeleted())
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + userId));

        // Reading somebody else's sign-in history is itself an administrative
        // act, so it is part of the trail
        auditLogService.record(
                "LOGIN_HISTORY_VIEWED",
                "User",
                user.getId(),
                "email=" + user.getEmail()
                        + ", by=" + currentAdminEmail());

        return loginActivityService.getHistoryForUser(userId);
    }

    @Override
    public InstructorSettings getInstructorSettings(Long instructorId) {
        User instructor = requireInstructor(instructorId);

        return settingsOf(instructor);
    }

    @Override
    public InstructorSettings updateInstructorSettings(
            Long instructorId,
            InstructorSettingsUpdateRequest request) {

        User instructor = requireInstructor(instructorId);

        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException(
                    "at least one setting must be supplied");
        }

        InstructorSettings settings = settingsOf(instructor);

        if (request.emailNotifications() != null) {
            settings.setEmailNotifications(request.emailNotifications());
        }

        if (request.courseAnnouncements() != null) {
            settings.setCourseAnnouncements(
                    request.courseAnnouncements());
        }

        if (request.profileVisible() != null) {
            settings.setProfileVisible(request.profileVisible());
        }

        if (request.timezone() != null) {
            settings.setTimezone(validTimezone(request.timezone()));
        }

        if (request.payoutCurrency() != null) {
            settings.setPayoutCurrency(
                    validCurrency(request.payoutCurrency()));
        }

        InstructorSettings saved =
                instructorSettingsRepository.save(settings);

        auditLogService.record(
                "INSTRUCTOR_SETTINGS_UPDATED",
                "InstructorSettings",
                saved.getId(),
                "instructor=" + instructorId
                        + ", fields=" + request.changedFields()
                        + ", by=" + currentAdminEmail());

        log.info("Administrator {} updated the settings of instructor {}",
                currentAdminEmail(),
                instructorId);

        return saved;
    }

    @Override
    public InstructorSettings updateInstructorCommission(
            Long instructorId,
            InstructorCommissionUpdateRequest request) {

        User instructor = requireInstructor(instructorId);

        BigDecimal commissionRate =
                request == null ? null : request.commissionRate();

        validateCommissionRate(commissionRate);

        InstructorSettings settings = settingsOf(instructor);

        BigDecimal previousRate = settings.getCommissionRate();

        settings.setCommissionRate(commissionRate);

        InstructorSettings saved =
                instructorSettingsRepository.save(settings);

        // The old and the new value both matter for a financial term
        auditLogService.record(
                "INSTRUCTOR_COMMISSION_UPDATED",
                "InstructorSettings",
                saved.getId(),
                "instructor=" + instructorId
                        + ", from=" + previousRate
                        + ", to=" + commissionRate
                        + ", by=" + currentAdminEmail());

        log.info("Administrator {} set the commission of instructor {} "
                        + "from {} to {}",
                currentAdminEmail(),
                instructorId,
                previousRate,
                commissionRate);

        return saved;
    }

    // An out-of-range page or an oversized page is clamped, not rejected
    private Pageable resolvePageable(Pageable pageable) {

        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, DEFAULT_SORT);
        }

        int page = Math.max(pageable.getPageNumber(), 0);

        int size = Math.min(
                Math.max(pageable.getPageSize(), 1),
                MAX_PAGE_SIZE);

        Sort sort = pageable.getSort().isSorted()
                ? pageable.getSort()
                : DEFAULT_SORT;

        return PageRequest.of(page, size, sort);
    }

    // An instructor is a live account whose role is INSTRUCTOR; anything else
    // behaves like a missing record
    private User requireInstructor(Long instructorId) {
        User instructor = userRepository.findById(instructorId)
                .filter(candidate -> !candidate.isDeleted())
                .orElseThrow(() -> new NotFoundException(
                        "Instructor not found: " + instructorId));

        if (instructor.getRole() != UserRole.INSTRUCTOR) {
            throw new NotFoundException(
                    "Instructor not found: " + instructorId);
        }

        return instructor;
    }

    // The row is created with the defaults on first access, so an
    // administrator never has to seed it by hand
    private InstructorSettings settingsOf(User instructor) {
        return instructorSettingsRepository
                .findByInstructorId(instructor.getId())
                .orElseGet(() -> {
                    InstructorSettings settings = new InstructorSettings();

                    settings.setInstructor(instructor);

                    return instructorSettingsRepository.save(settings);
                });
    }

    private String validTimezone(String timezone) {
        String trimmed = timezone.trim();

        if (trimmed.isEmpty() || trimmed.length() > MAX_TIMEZONE_LENGTH) {
            throw new IllegalArgumentException(
                    "timezone must be 1 to "
                            + MAX_TIMEZONE_LENGTH + " characters");
        }

        return trimmed;
    }

    private String validCurrency(String currency) {

        if (!currency.matches(CURRENCY_PATTERN)) {
            throw new IllegalArgumentException(
                    "payoutCurrency must be a three letter code");
        }

        return currency.toUpperCase(Locale.ROOT);
    }

    private void validateCommissionRate(BigDecimal commissionRate) {

        if (commissionRate == null) {
            throw new IllegalArgumentException(
                    "commissionRate must not be null");
        }

        if (commissionRate.compareTo(MIN_COMMISSION_RATE) < 0
                || commissionRate.compareTo(MAX_COMMISSION_RATE) > 0) {

            throw new IllegalArgumentException(
                    "commissionRate must be between 0 and 100");
        }

        if (commissionRate.stripTrailingZeros().scale()
                > MAX_COMMISSION_SCALE) {

            throw new IllegalArgumentException(
                    "commissionRate must have at most "
                            + MAX_COMMISSION_SCALE + " decimal places");
        }
    }

    // The actor of every audit row this class writes; a call outside a request
    // keeps the entry with a null actor instead of failing
    private String currentAdminEmail() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        return authentication.getName();
    }
}
