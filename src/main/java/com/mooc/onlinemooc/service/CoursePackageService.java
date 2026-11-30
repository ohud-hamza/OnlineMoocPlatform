package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.CoursePackageItemRequest;
import com.mooc.onlinemooc.dto.CoursePackageItemResponse;
import com.mooc.onlinemooc.dto.CoursePackageRequest;
import com.mooc.onlinemooc.dto.CoursePackageResponse;
import com.mooc.onlinemooc.dto.CoursePackageUpdateRequest;

import java.util.List;

public interface CoursePackageService {

    CoursePackageResponse getPackageById(Long id);

    List<CoursePackageResponse> getAllPackages();

    List<CoursePackageResponse> getPackagesByInstructor(Long instructorId);

    CoursePackageResponse createPackage(CoursePackageRequest request);

    CoursePackageResponse updatePackage(
            Long id,
            CoursePackageUpdateRequest request);

    CoursePackageResponse publishPackage(Long id);

    void deletePackage(Long id);

    List<CoursePackageItemResponse> getPackageItems(Long packageId);

    CoursePackageItemResponse addCourseToPackage(
            Long packageId,
            CoursePackageItemRequest request);

    void removeCourseFromPackage(Long packageId, Long itemId);
}
