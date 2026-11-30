package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.CourseWishlistRequest;
import com.mooc.onlinemooc.dto.CourseWishlistResponse;
import com.mooc.onlinemooc.service.CourseWishlistService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class CourseWishlistController {

    private final CourseWishlistService courseWishlistService;

    public CourseWishlistController(
            CourseWishlistService courseWishlistService) {
        this.courseWishlistService = courseWishlistService;
    }

    // Get wishlist entry by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseWishlistResponse> getWishlistItemById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                courseWishlistService.getWishlistItemById(id));
    }

    // Get the wishlist of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CourseWishlistResponse>> getWishlistByUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(
                courseWishlistService.getWishlistByUser(userId));
    }

    // Save a course to a wishlist
    @PostMapping
    public ResponseEntity<CourseWishlistResponse> addToWishlist(
            @RequestBody CourseWishlistRequest request) {
        CourseWishlistResponse wishlistItem =
                courseWishlistService.addToWishlist(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistItem);
    }

    // Remove a wishlist entry by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long id) {
        courseWishlistService.removeFromWishlist(id);
        return ResponseEntity.noContent().build();
    }

    // Remove a course from a user's wishlist
    @DeleteMapping("/user/{userId}/course/{courseId}")
    public ResponseEntity<Void> removeCourseFromWishlist(
            @PathVariable Long userId,
            @PathVariable Long courseId) {
        courseWishlistService.removeCourseFromWishlist(
                userId,
                courseId);

        return ResponseEntity.noContent().build();
    }
}
