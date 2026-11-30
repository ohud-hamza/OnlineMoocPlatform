package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.CourseWishlistRequest;
import com.mooc.onlinemooc.dto.CourseWishlistResponse;

import java.util.List;

public interface CourseWishlistService {

    CourseWishlistResponse getWishlistItemById(Long id);

    List<CourseWishlistResponse> getWishlistByUser(Long userId);

    CourseWishlistResponse addToWishlist(CourseWishlistRequest request);

    void removeFromWishlist(Long id);

    void removeCourseFromWishlist(Long userId, Long courseId);
}
