package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.CourseComparisonResponse;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.Lesson;
import com.mooc.onlinemooc.entity.Review;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CoursePrerequisiteRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.CourseWishlistRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.LessonRepository;
import com.mooc.onlinemooc.repository.ReviewRepository;
import com.mooc.onlinemooc.service.CourseComparisonService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CourseComparisonServiceImpl
        implements CourseComparisonService {

    private static final int MAX_COURSES = 5;

    private static final List<EnrollmentStatus> COUNTED_ENROLLMENTS =
            List.of(
                    EnrollmentStatus.ACTIVE,
                    EnrollmentStatus.COMPLETED);

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ReviewRepository reviewRepository;
    private final CoursePrerequisiteRepository
            coursePrerequisiteRepository;
    private final CourseWishlistRepository courseWishlistRepository;

    public CourseComparisonServiceImpl(
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            EnrollmentRepository enrollmentRepository,
            ReviewRepository reviewRepository,
            CoursePrerequisiteRepository coursePrerequisiteRepository,
            CourseWishlistRepository courseWishlistRepository) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.reviewRepository = reviewRepository;
        this.coursePrerequisiteRepository =
                coursePrerequisiteRepository;
        this.courseWishlistRepository = courseWishlistRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseComparisonResponse> compareCourses(
            List<Long> courseIds) {
        return distinctIds(courseIds)
                .stream()
                .map(this::buildColumn)
                .toList();
    }

    private List<Long> distinctIds(List<Long> courseIds) {
        if (courseIds == null) {
            throw new IllegalArgumentException(
                    "At least two course ids are required");
        }

        List<Long> distinctIds = courseIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (distinctIds.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two different course ids are required");
        }

        if (distinctIds.size() > MAX_COURSES) {
            throw new IllegalArgumentException(
                    "At most " + MAX_COURSES
                            + " courses can be compared at once");
        }

        return distinctIds;
    }

    private CourseComparisonResponse buildColumn(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + courseId));

        List<Lesson> lessons =
                lessonRepository.findBySectionCourseId(courseId);

        List<Review> reviews =
                reviewRepository.findByCourseIdOrderByCreatedAtDesc(
                        courseId);

        long totalDurationSeconds = lessons.stream()
                .map(Lesson::getDurationSeconds)
                .filter(Objects::nonNull)
                .mapToLong(Integer::longValue)
                .sum();

        return new CourseComparisonResponse(
                course.getId(),
                course.getTitle(),
                course.getThumbnailUrl(),
                course.getPrice(),
                course.getStatus(),
                course.getCategory().getName(),
                course.getInstructor().getFullName(),
                lessons.size(),
                totalDurationSeconds,
                enrollmentRepository.countByCourseIdAndStatusIn(
                        courseId,
                        COUNTED_ENROLLMENTS),
                reviews.size(),
                averageRating(reviews),
                coursePrerequisiteRepository.countByCourseId(courseId),
                courseWishlistRepository.countByCourseId(courseId));
    }

    private BigDecimal averageRating(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return null;
        }

        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0);

        return BigDecimal.valueOf(average)
                .setScale(1, RoundingMode.HALF_UP);
    }
}
