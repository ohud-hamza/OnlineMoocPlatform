package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.DiscussionReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing DiscussionReply records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {

    List<DiscussionReply> findByDiscussionIdOrderByCreatedAtAsc(
            Long discussionId);

    List<DiscussionReply> findByAuthorId(Long authorId);
}
