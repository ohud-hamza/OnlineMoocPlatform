package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CoursePackage;
import com.mooc.onlinemooc.entity.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing CoursePackage records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CoursePackageRepository extends JpaRepository<CoursePackage, Long> {

    List<CoursePackage> findByDeletedFalse();

    List<CoursePackage> findByInstructorIdAndDeletedFalse(Long instructorId);

    List<CoursePackage> findByStatusAndDeletedFalse(CourseStatus status);
}
