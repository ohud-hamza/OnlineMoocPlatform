package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorExperienceRepository
        extends JpaRepository<InstructorExperience, Long> {

    List<InstructorExperience> findByInstructorProfileIdOrderByStartDateDesc(
            Long instructorProfileId);
}
