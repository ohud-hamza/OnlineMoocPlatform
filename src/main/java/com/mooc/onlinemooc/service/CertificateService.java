package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Certificate;

import java.util.List;

public interface CertificateService {

    Certificate getCertificateById(Long id);

    List<Certificate> getAllCertificates();

    List<Certificate> getCertificatesByStudent(Long studentId);

    List<Certificate> getCertificatesByCourse(Long courseId);

    Certificate getCertificateByStudentAndCourse(
            Long studentId,
            Long courseId);

    Certificate createCertificate(Certificate certificate);

    Certificate updateCertificate(
            Long id,
            Certificate updatedCertificate);

    void deleteCertificate(Long id);
}
