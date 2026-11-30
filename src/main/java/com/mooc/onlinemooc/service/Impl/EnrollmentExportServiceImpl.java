package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.service.EnrollmentExportService;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnrollmentExportServiceImpl
        implements EnrollmentExportService {

    private static final String HEADER = "enrollment_id,student_id,"
            + "student_name,student_email,course_id,course_title,"
            + "status,enrolled_at,completed_at";

    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentExportServiceImpl(
            EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportEnrollmentsAsCsv() {
        StringBuilder csv = new StringBuilder(HEADER)
                .append(System.lineSeparator());

        for (Enrollment enrollment :
                enrollmentRepository.findAll(Sort.by("id"))) {

            csv.append(String.join(",",
                            String.valueOf(enrollment.getId()),
                            String.valueOf(
                                    enrollment.getUser().getId()),
                            escape(enrollment.getUser().getFullName()),
                            escape(enrollment.getUser().getEmail()),
                            String.valueOf(
                                    enrollment.getCourse().getId()),
                            escape(enrollment.getCourse().getTitle()),
                            enrollment.getStatus().name(),
                            String.valueOf(
                                    enrollment.getEnrolledAt()),
                            String.valueOf(
                                    enrollment.getCompletedAt())))
                    .append(System.lineSeparator());
        }

        return csv.toString();
    }

    // A comma, a quote or a line break inside a value would shift every
    // column after it, so such a value is quoted and its quotes doubled
    private String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        if (value.contains(",")
                || value.contains("\"")
                || value.contains("\n")
                || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
