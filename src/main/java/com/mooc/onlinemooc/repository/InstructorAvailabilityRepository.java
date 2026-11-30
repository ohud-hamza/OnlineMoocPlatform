package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorAvailabilityRepository
        extends JpaRepository<InstructorAvailability, Long> {

    // The day of week is stored by name, the chronological order is applied
    // by the service
    List<InstructorAvailability> findByInstructorProfileId(
            Long instructorProfileId);
}
