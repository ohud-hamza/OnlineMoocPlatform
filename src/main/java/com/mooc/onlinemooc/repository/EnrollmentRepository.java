
package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByUserId(Long userId);

    List<Enrollment> findByCourseId(Long courseId);

    // A student's own history, newest seat first
    List<Enrollment> findByUserIdOrderByEnrolledAtDesc(Long userId);

    boolean existsByUserIdAndCourseId(
            Long userId,
            Long courseId);

    // Used to check a prerequisite: an active or a finished seat counts
    boolean existsByUserIdAndCourseIdAndStatusIn(
            Long userId,
            Long courseId,
            Collection<EnrollmentStatus> statuses);

    long countByCourseIdAndStatusIn(
            Long courseId,
            Collection<EnrollmentStatus> statuses);

    // The administrative register. A null filter is not a filter, so the
    // "is null" test lets one query serve every combination of the three
    @Query("""
            select e from Enrollment e
            where (:studentId is null or e.user.id = :studentId)
              and (:courseId is null or e.course.id = :courseId)
              and (:status is null or e.status = :status)
            """)
    Page<Enrollment> search(
            @Param("studentId") Long studentId,
            @Param("courseId") Long courseId,
            @Param("status") EnrollmentStatus status,
            Pageable pageable);
}

