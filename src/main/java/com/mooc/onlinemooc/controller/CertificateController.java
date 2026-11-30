package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Certificate;
import com.mooc.onlinemooc.service.CertificateService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/certificates")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(
            CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    // Get all certificates
    @GetMapping
    public ResponseEntity<List<Certificate>> getAllCertificates() {
        return ResponseEntity.ok(
                certificateService.getAllCertificates());
    }

    // Get certificate by ID
    @GetMapping("/{id}")
    public ResponseEntity<Certificate> getCertificateById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                certificateService.getCertificateById(id));
    }

    // Get all certificates of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Certificate>> getCertificatesByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(
                certificateService.getCertificatesByStudent(studentId));
    }

    // Get all certificates of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Certificate>> getCertificatesByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                certificateService.getCertificatesByCourse(courseId));
    }

    // Get the certificate of a student for a course
    @GetMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<Certificate> getCertificateByStudentAndCourse(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                certificateService.getCertificateByStudentAndCourse(
                        studentId, courseId));
    }

    // Create a certificate
    @PostMapping
    public ResponseEntity<Certificate> createCertificate(
            @RequestBody Certificate certificate) {
        Certificate createdCertificate =
                certificateService.createCertificate(certificate);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCertificate);
    }

    // Update a certificate
    @PutMapping("/{id}")
    public ResponseEntity<Certificate> updateCertificate(
            @PathVariable Long id,
            @RequestBody Certificate certificate) {
        return ResponseEntity.ok(
                certificateService.updateCertificate(id, certificate));
    }

    // Delete a certificate
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(
            @PathVariable Long id) {
        certificateService.deleteCertificate(id);
        return ResponseEntity.noContent().build();
    }
}
