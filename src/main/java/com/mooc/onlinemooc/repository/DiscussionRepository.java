package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Discussion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Discussion records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface DiscussionRepository extends JpaRepository<Discussion, Long> {

    List<Discussion> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    List<Discussion> findByAuthorId(Long authorId);
}
