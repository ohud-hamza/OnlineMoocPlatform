package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorEducation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorEducationRepository
        extends JpaRepository<InstructorEducation, Long> {

    List<InstructorEducation> findByInstructorProfileIdOrderByStartDateDesc(
            Long instructorProfileId);
}
