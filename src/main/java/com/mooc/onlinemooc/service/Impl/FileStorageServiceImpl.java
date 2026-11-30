package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.service.FileStorageService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Writes uploads to a directory on the local filesystem, so no file bytes are
 * ever persisted in the database, only the relative path handed back here.
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger log =
            LoggerFactory.getLogger(FileStorageServiceImpl.class);

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("png", "jpg", "jpeg", "webp", "pdf");

    // Keeps a category from escaping the upload root
    private static final String CATEGORY_PATTERN = "[a-z][a-z-]{0,29}";

    private final Path uploadRoot;

    private final long maxBytes;

    public FileStorageServiceImpl(
            @Value("${app.storage.upload-dir:uploads}") String uploadDir,
            @Value("${app.storage.max-bytes:5242880}") long maxBytes) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
    }

    @Override
    public String store(MultipartFile file, String category) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "file must not be empty");
        }

        if (file.getSize() > maxBytes) {
            throw new IllegalArgumentException(
                    "file exceeds the " + maxBytes + " byte limit");
        }

        String extension = extensionOf(file.getOriginalFilename());

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "unsupported file type: " + extension);
        }

        if (category == null || !category.matches(CATEGORY_PATTERN)) {
            throw new IllegalArgumentException(
                    "invalid storage category");
        }

        String relativePath = category + "/"
                + UUID.randomUUID() + "." + extension;

        Path target = uploadRoot.resolve(relativePath).normalize();

        try {
            Files.createDirectories(target.getParent());

            try (InputStream input = file.getInputStream()) {
                Files.copy(
                        input,
                        target,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to store the uploaded file",
                    exception);
        }

        return relativePath;
    }

    @Override
    public void delete(String storedPath) {

        if (storedPath == null || storedPath.isBlank()) {
            return;
        }

        Path target = uploadRoot.resolve(storedPath).normalize();

        // A stored path may come back from a client, so it must stay inside
        // the upload root
        if (!target.startsWith(uploadRoot)) {
            log.warn("Refusing to delete {} outside the upload root",
                    storedPath);
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            log.warn("Failed to delete the stored file {}", storedPath,
                    exception);
        }
    }

    private String extensionOf(String filename) {

        if (filename == null) {
            return "";
        }

        int dot = filename.lastIndexOf('.');

        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }

        return filename.substring(dot + 1).toLowerCase();
    }
}
