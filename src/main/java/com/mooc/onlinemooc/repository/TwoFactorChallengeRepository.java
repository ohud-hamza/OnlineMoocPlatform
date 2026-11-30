package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.TwoFactorChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TwoFactorChallengeRepository
        extends JpaRepository<TwoFactorChallenge, Long> {
}
