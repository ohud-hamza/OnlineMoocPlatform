package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for managing Message records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySenderIdOrderBySentAtDesc(Long senderId);

    List<Message> findByReceiverIdOrderBySentAtDesc(Long receiverId);

    List<Message> findByReceiverIdAndReadAtIsNullOrderBySentAtDesc(
            Long receiverId);
}
