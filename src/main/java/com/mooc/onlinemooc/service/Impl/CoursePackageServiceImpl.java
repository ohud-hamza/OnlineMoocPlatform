package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.CoursePackageItemRequest;
import com.mooc.onlinemooc.dto.CoursePackageItemResponse;
import com.mooc.onlinemooc.dto.CoursePackageRequest;
import com.mooc.onlinemooc.dto.CoursePackageResponse;
import com.mooc.onlinemooc.dto.CoursePackageUpdateRequest;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CoursePackage;
import com.mooc.onlinemooc.entity.CoursePackageItem;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CoursePackageItemRepository;
import com.mooc.onlinemooc.repository.CoursePackageRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.CoursePackageService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CoursePackageServiceImpl
        implements CoursePackageService {

    private final CoursePackageRepository coursePackageRepository;
    private final CoursePackageItemRepository coursePackageItemRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public CoursePackageServiceImpl(
            CoursePackageRepository coursePackageRepository,
            CoursePackageItemRepository coursePackageItemRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.coursePackageRepository = coursePackageRepository;
        this.coursePackageItemRepository = coursePackageItemRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public CoursePackageResponse getPackageById(Long id) {
        return toResponse(getPackage(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoursePackageResponse> getAllPackages() {
        return coursePackageRepository.findByDeletedFalse()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoursePackageResponse> getPackagesByInstructor(
            Long instructorId) {
        return coursePackageRepository
                .findByInstructorIdAndDeletedFalse(instructorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CoursePackageResponse createPackage(
            CoursePackageRequest request) {
        if (request.instructorId() == null) {
            throw new IllegalArgumentException(
                    "An instructor id is required");
        }

        User instructor = userRepository.findById(request.instructorId())
                .orElseThrow(() -> new NotFoundException(
                        "Instructor not found: "
                                + request.instructorId()));

        if (instructor.getRole() != UserRole.INSTRUCTOR
                && instructor.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "User is not allowed to offer a package: "
                            + request.instructorId());
        }

        CoursePackage coursePackage = new CoursePackage();
        coursePackage.setInstructor(instructor);
        coursePackage.setTitle(
                requireText(request.title(), "title"));
        coursePackage.setDescription(
                requireText(request.description(), "description"));
        coursePackage.setPrice(resolvePrice(request.price()));

        CoursePackage savedPackage =
                coursePackageRepository.save(coursePackage);

        auditLogService.record(
                "COURSE_PACKAGE_CREATED",
                "CoursePackage",
                savedPackage.getId(),
                "title=" + savedPackage.getTitle()
                        + ", price=" + savedPackage.getPrice());

        return toResponse(savedPackage);
    }

    @Override
    public CoursePackageResponse updatePackage(
            Long id,
            CoursePackageUpdateRequest request) {
        if (request.isEmpty()) {
            throw new IllegalArgumentException(
                    "No package field to update");
        }

        CoursePackage existingPackage = getPackage(id);

        if (request.title() != null) {
            existingPackage.setTitle(
                    requireText(request.title(), "title"));
        }

        if (request.description() != null) {
            existingPackage.setDescription(
                    requireText(request.description(), "description"));
        }

        if (request.price() != null) {
            existingPackage.setPrice(
                    resolvePrice(request.price()));
        }

        CoursePackage savedPackage =
                coursePackageRepository.save(existingPackage);

        auditLogService.record(
                "COURSE_PACKAGE_UPDATED",
                "CoursePackage",
                savedPackage.getId(),
                "title=" + savedPackage.getTitle()
                        + ", price=" + savedPackage.getPrice());

        return toResponse(savedPackage);
    }

    @Override
    public CoursePackageResponse publishPackage(Long id) {
        CoursePackage existingPackage = getPackage(id);

        CourseStatus previousStatus = existingPackage.getStatus();

        existingPackage.setStatus(CourseStatus.PUBLISHED);

        if (existingPackage.getPublishedAt() == null) {
            existingPackage.setPublishedAt(LocalDateTime.now());
        }

        CoursePackage publishedPackage =
                coursePackageRepository.save(existingPackage);

        auditLogService.record(
                "COURSE_PACKAGE_PUBLISHED",
                "CoursePackage",
                publishedPackage.getId(),
                "status " + previousStatus + " -> "
                        + CourseStatus.PUBLISHED);

        return toResponse(publishedPackage);
    }

    @Override
    public void deletePackage(Long id) {
        CoursePackage coursePackage = getPackage(id);

        String details = "title=" + coursePackage.getTitle()
                + ", status=" + coursePackage.getStatus();

        coursePackage.setDeleted(true);
        coursePackageRepository.save(coursePackage);

        auditLogService.record(
                "COURSE_PACKAGE_DELETED",
                "CoursePackage",
                id,
                details);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoursePackageItemResponse> getPackageItems(
            Long packageId) {
        getPackage(packageId);

        return coursePackageItemRepository
                .findByCoursePackageIdOrderBySortOrderAsc(packageId)
                .stream()
                .map(this::toItemResponse)
                .toList();
    }

    @Override
    public CoursePackageItemResponse addCourseToPackage(
            Long packageId,
            CoursePackageItemRequest request) {
        CoursePackage coursePackage = getPackage(packageId);

        if (request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A course id is required");
        }

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + request.courseId()));

        if (coursePackageItemRepository
                .findByCoursePackageIdAndCourseId(
                        packageId,
                        request.courseId())
                .isPresent()) {
            throw new ConflictException(
                    "Course is already part of the package: "
                            + request.courseId());
        }

        CoursePackageItem item = new CoursePackageItem();
        item.setCoursePackage(coursePackage);
        item.setCourse(course);
        item.setSortOrder(
                resolveSortOrder(packageId, request.sortOrder()));

        return toItemResponse(
                coursePackageItemRepository.save(item));
    }

    @Override
    public void removeCourseFromPackage(Long packageId, Long itemId) {
        getPackage(packageId);

        CoursePackageItem item = coursePackageItemRepository
                .findById(itemId)
                .filter(found -> found.getCoursePackage()
                        .getId()
                        .equals(packageId))
                .orElseThrow(() -> new NotFoundException(
                        "Course package item not found: " + itemId));

        coursePackageItemRepository.delete(item);
    }

    private CoursePackage getPackage(Long id) {
        return coursePackageRepository.findById(id)
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new NotFoundException(
                        "Course package not found: " + id));
    }

    private CoursePackageResponse toResponse(CoursePackage coursePackage) {
        return new CoursePackageResponse(
                coursePackage.getId(),
                coursePackage.getInstructor().getId(),
                coursePackage.getInstructor().getFullName(),
                coursePackage.getTitle(),
                coursePackage.getDescription(),
                coursePackage.getPrice(),
                coursePackage.getStatus(),
                coursePackageItemRepository.countByCoursePackageId(
                        coursePackage.getId()),
                coursePackage.getPublishedAt(),
                coursePackage.getCreatedAt());
    }

    private CoursePackageItemResponse toItemResponse(
            CoursePackageItem item) {
        return new CoursePackageItemResponse(
                item.getId(),
                item.getCoursePackage().getId(),
                item.getCourse().getId(),
                item.getCourse().getTitle(),
                item.getSortOrder());
    }

    private int resolveSortOrder(
            Long packageId,
            Integer requestedSortOrder) {
        if (requestedSortOrder != null) {
            return requestedSortOrder;
        }

        return (int) coursePackageItemRepository
                .countByCoursePackageId(packageId);
    }

    private BigDecimal resolvePrice(BigDecimal price) {
        if (price == null) {
            return BigDecimal.ZERO;
        }

        if (price.signum() < 0) {
            throw new IllegalArgumentException(
                    "The price cannot be negative");
        }

        return price;
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "The " + field + " is required");
        }

        return value.trim();
    }
}
