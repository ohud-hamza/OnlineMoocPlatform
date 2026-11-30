package com.mooc.onlinemooc.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Stores uploaded files outside the database. The returned value is the path
 * relative to the configured upload root, which is what the owning record
 * keeps in its url column.
 */
public interface FileStorageService {

    String store(MultipartFile file, String category);

    void delete(String storedPath);
}
