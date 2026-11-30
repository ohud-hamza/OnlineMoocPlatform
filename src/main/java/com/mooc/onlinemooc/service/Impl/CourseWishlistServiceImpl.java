package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.CourseWishlistRequest;
import com.mooc.onlinemooc.dto.CourseWishlistResponse;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseWishlist;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.CourseWishlistRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.CourseWishlistService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseWishlistServiceImpl
        implements CourseWishlistService {

    private final CourseWishlistRepository courseWishlistRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseWishlistServiceImpl(
            CourseWishlistRepository courseWishlistRepository,
            CourseRepository courseRepository,
            UserRepository userRepository) {
        this.courseWishlistRepository = courseWishlistRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseWishlistResponse getWishlistItemById(Long id) {
        return toResponse(getWishlistItem(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseWishlistResponse> getWishlistByUser(Long userId) {
        return courseWishlistRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CourseWishlistResponse addToWishlist(
            CourseWishlistRequest request) {
        if (request.userId() == null || request.courseId() == null) {
            throw new IllegalArgumentException(
                    "A user id and a course id are required");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + request.userId()));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException(
                        "Course not found: " + request.courseId()));

        if (courseWishlistRepository.existsByUserIdAndCourseId(
                request.userId(),
                request.courseId())) {
            throw new ConflictException(
                    "Course is already on the wishlist: "
                            + request.courseId());
        }

        CourseWishlist wishlist = new CourseWishlist();
        wishlist.setUser(user);
        wishlist.setCourse(course);

        return toResponse(courseWishlistRepository.save(wishlist));
    }

    @Override
    public void removeFromWishlist(Long id) {
        courseWishlistRepository.delete(getWishlistItem(id));
    }

    @Override
    public void removeCourseFromWishlist(
            Long userId,
            Long courseId) {
        CourseWishlist wishlist = courseWishlistRepository
                .findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new NotFoundException(
                        "Course is not on the wishlist: " + courseId));

        courseWishlistRepository.delete(wishlist);
    }

    private CourseWishlist getWishlistItem(Long id) {
        return courseWishlistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Wishlist entry not found: " + id));
    }

    private CourseWishlistResponse toResponse(
            CourseWishlist wishlist) {
        return new CourseWishlistResponse(
                wishlist.getId(),
                wishlist.getUser().getId(),
                wishlist.getCourse().getId(),
                wishlist.getCourse().getTitle(),
                wishlist.getCreatedAt());
    }
}
