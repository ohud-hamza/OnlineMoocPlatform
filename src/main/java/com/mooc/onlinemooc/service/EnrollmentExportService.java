package com.mooc.onlinemooc.service;

public interface EnrollmentExportService {

    // A CSV with one row per enrollment, header included
    String exportEnrollmentsAsCsv();
}
