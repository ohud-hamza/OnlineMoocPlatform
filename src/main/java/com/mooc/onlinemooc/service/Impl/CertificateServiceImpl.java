package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Certificate;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CertificateRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.CertificateService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final AuditLogService auditLogService;

    public CertificateServiceImpl(
            CertificateRepository certificateRepository,
            AuditLogService auditLogService) {
        this.certificateRepository = certificateRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Certificate getCertificateById(Long id) {
        return certificateRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Certificate not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Certificate> getAllCertificates() {
        return certificateRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Certificate> getCertificatesByStudent(Long studentId) {
        return certificateRepository.findByStudentId(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Certificate> getCertificatesByCourse(Long courseId) {
        return certificateRepository.findByCourseId(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public Certificate getCertificateByStudentAndCourse(
            Long studentId,
            Long courseId) {
        return certificateRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Certificate not found for student "
                                        + studentId
                                        + " and course "
                                        + courseId));
    }

    @Override
    public Certificate createCertificate(Certificate certificate) {
        Certificate savedCertificate =
                certificateRepository.save(certificate);

        auditLogService.record(
                "CERTIFICATE_ISSUED",
                "Certificate",
                savedCertificate.getId(),
                "student=" + savedCertificate.getStudent().getId()
                        + ", course="
                        + savedCertificate.getCourse().getId()
                        + ", number="
                        + savedCertificate.getCertificateNumber());

        return savedCertificate;
    }

    @Override
    public Certificate updateCertificate(
            Long id,
            Certificate updatedCertificate) {
        Certificate existingCertificate = getCertificateById(id);

        existingCertificate.setCertificateUrl(
                updatedCertificate.getCertificateUrl());

        return certificateRepository.save(existingCertificate);
    }

    @Override
    public void deleteCertificate(Long id) {
        Certificate certificate = getCertificateById(id);
        certificateRepository.delete(certificate);
    }
}
