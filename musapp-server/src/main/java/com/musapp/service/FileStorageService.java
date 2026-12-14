package com.musapp.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    @Value("${file.storage.path:./uploads}")
    private String storagePath;

    @Value("${file.storage.url-prefix:http://localhost:8080/uploads}")
    private String urlPrefix;

    /**
     * Upload file to local storage
     * @return file URL
     */
    public String uploadFile(MultipartFile file, String directory) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID() + extension;

            Path uploadPath = Paths.get(storagePath, directory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = urlPrefix + "/" + directory + "/" + filename;
            log.info("File uploaded successfully: {}", fileUrl);
            return fileUrl;
        } catch (IOException e) {
            log.error("Error uploading file", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    /**
     * Upload file from InputStream
     */
    public String uploadFile(InputStream inputStream, String filename, String contentType, String directory) {
        try {
            String extension = "";
            if (filename != null && filename.contains(".")) {
                extension = filename.substring(filename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID() + extension;

            Path uploadPath = Paths.get(storagePath, directory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(storedFilename);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

            return urlPrefix + "/" + directory + "/" + storedFilename;
        } catch (IOException e) {
            log.error("Error uploading file from stream", e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    /**
     * Get file URL
     */
    public String getFileUrl(String fileKey) {
        // If it's already a full URL, return as is
        if (fileKey.startsWith("http")) {
            return fileKey;
        }
        return urlPrefix + "/" + fileKey;
    }

    /**
     * Delete file
     */
    public void deleteFile(String fileKey) {
        try {
            // Extract path from URL
            String relativePath = fileKey.replace(urlPrefix + "/", "");
            Path filePath = Paths.get(storagePath, relativePath);
            Files.deleteIfExists(filePath);
            log.info("File deleted: {}", fileKey);
        } catch (IOException e) {
            log.error("Error deleting file", e);
        }
    }
}
