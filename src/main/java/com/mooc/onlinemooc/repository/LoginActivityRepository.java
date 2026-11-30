package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.LoginActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoginActivityRepository
        extends JpaRepository<LoginActivity, Long> {

    // The history shown to an account owner
    List<LoginActivity> findTop20ByUserIdOrderByOccurredAtDesc(Long userId);

    // The full history an administrator looks at
    List<LoginActivity> findByUserIdOrderByOccurredAtDesc(Long userId);

    // The history shown to an administrator
    List<LoginActivity> findTop100ByOrderByOccurredAtDesc();
}
