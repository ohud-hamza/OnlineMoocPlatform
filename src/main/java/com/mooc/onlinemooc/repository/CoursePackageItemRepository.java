package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CoursePackageItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing CoursePackageItem records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CoursePackageItemRepository extends JpaRepository<CoursePackageItem, Long> {

    List<CoursePackageItem> findByCoursePackageIdOrderBySortOrderAsc(Long packageId);

    Optional<CoursePackageItem> findByCoursePackageIdAndCourseId(Long packageId, Long courseId);

    long countByCoursePackageId(Long packageId);
}
