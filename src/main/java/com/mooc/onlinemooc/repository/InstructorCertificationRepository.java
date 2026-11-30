package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorCertification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorCertificationRepository
        extends JpaRepository<InstructorCertification, Long> {

    List<InstructorCertification> findByInstructorProfileIdOrderByIssueDateDesc(
            Long instructorProfileId);
}
