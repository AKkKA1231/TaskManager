package com.taskmaster.service;

import com.taskmaster.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * FileStorageService manages file upload and download on the local disk.
 *
 * - Creates the upload directory on startup
 * - Stores files with UUID-based unique names to prevent collisions
 * - Validates that file names are clean (no path traversal)
 * - Resolves stored files as Spring Resource for streaming downloads
 */
@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${app.file.upload-dir:./uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Creates the upload directory if it does not exist.
     */
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (IOException ex) {
            throw new FileStorageException("Could not create upload directory", ex);
        }
    }

    /**
     * Stores an uploaded file on disk with a UUID-prefixed name.
     *
     * @param file the uploaded multipart file
     * @return the stored file name (UUID + original extension)
     * @throws FileStorageException if file name is invalid or write fails
     */
    public String storeFile(MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() != null
                ? file.getOriginalFilename() : "unknown");

        // Security: reject file names containing path traversal sequences
        if (originalFileName.contains("..")) {
            throw new FileStorageException(
                    "Invalid file name: '" + originalFileName + "' contains path traversal sequence");
        }

        // Generate unique file name: UUID + original extension
        String extension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalFileName.substring(dotIndex);
        }
        String storedFileName = UUID.randomUUID().toString() + extension;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return storedFileName;
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file '" + originalFileName + "'", ex);
        }
    }

    /**
     * Loads a stored file as a Spring Resource for streaming download.
     *
     * @param fileName the stored file name
     * @return a Resource pointing to the file
     * @throws FileStorageException if the file does not exist or is unreadable
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileStorageException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("File not found: " + fileName, ex);
        }
    }

    /**
     * Returns the absolute path string for a stored file.
     */
    public String getFilePath(String storedFileName) {
        return this.fileStorageLocation.resolve(storedFileName).toString();
    }
}
