package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Assignment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing Assignment records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseId(Long courseId);

    // Taken as the first statement of a hand-in: the row lock serialises the
    // numbering of attempts for this assignment, so two simultaneous hand-ins
    // cannot both allocate the same attempt number
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Assignment a where a.id = :id")
    Optional<Assignment> findByIdForUpdate(@Param("id") Long id);

    // The work whose deadline falls inside a window, used by the reminder run
    List<Assignment> findByDueAtBetweenOrderByDueAtAsc(
            LocalDateTime from,
            LocalDateTime until);
}
