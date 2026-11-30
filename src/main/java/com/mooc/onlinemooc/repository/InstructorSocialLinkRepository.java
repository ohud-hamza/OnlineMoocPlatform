package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.InstructorSocialLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstructorSocialLinkRepository
        extends JpaRepository<InstructorSocialLink, Long> {

    List<InstructorSocialLink> findByInstructorProfileId(
            Long instructorProfileId);
}
