package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Announcement records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    List<Announcement> findByCourseIsNullOrderByCreatedAtDesc();

    List<Announcement> findByAuthorId(Long authorId);
}
