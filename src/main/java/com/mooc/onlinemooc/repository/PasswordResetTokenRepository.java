package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing PasswordResetToken records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    List<PasswordResetToken> findByUserIdOrderByCreatedAtDesc(
            Long userId);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
}
