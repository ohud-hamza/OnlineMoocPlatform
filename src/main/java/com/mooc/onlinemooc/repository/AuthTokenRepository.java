package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthTokenRepository extends JpaRepository<AuthToken, Long> {

    Optional<AuthToken> findByTokenHash(String tokenHash);

    List<AuthToken> findByUserIdAndRevokedAtIsNull(Long userId);
}
