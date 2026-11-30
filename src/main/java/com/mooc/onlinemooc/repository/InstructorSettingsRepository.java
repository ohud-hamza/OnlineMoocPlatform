package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstructorSettingsRepository
        extends JpaRepository<InstructorSettings, Long> {

    // The settings row belongs to the instructor account, so the derived
    // query walks instructor.id
    Optional<InstructorSettings> findByInstructorId(Long instructorId);
}
