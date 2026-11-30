package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing Certificate records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByStudentId(Long studentId);

    List<Certificate> findByCourseId(Long courseId);

    Optional<Certificate> findByStudentIdAndCourseId(
            Long studentId,
            Long courseId);
}
