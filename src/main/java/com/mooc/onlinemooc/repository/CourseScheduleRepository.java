package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for managing CourseSchedule records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {

    List<CourseSchedule> findByCourseIdOrderByStartAtAsc(Long courseId);

    List<CourseSchedule> findByCourseIdAndStartAtAfterOrderByStartAtAsc(
            Long courseId,
            LocalDateTime from);
}
