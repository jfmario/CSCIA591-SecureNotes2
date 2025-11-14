package com.vibenotes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

  @Value("${file.upload-dir:uploads/avatars}")
  private String uploadDir;

  private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
  private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
      "image/jpeg",
      "image/jpg",
      "image/png",
      "image/gif",
      "image/webp"
  );

  public String storeFile(MultipartFile file, String username) throws IOException {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("File is empty");
    }

    // Validate file size
    if (file.getSize() > MAX_FILE_SIZE) {
      throw new IllegalArgumentException("File size exceeds maximum allowed size of 5MB");
    }

    // Validate content type
    String contentType = file.getContentType();
    if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
      throw new IllegalArgumentException("Invalid file type. Only JPEG, PNG, GIF, and WebP images are allowed");
    }

    // Create upload directory if it doesn't exist
    Path uploadPath = Paths.get(uploadDir);
    if (!Files.exists(uploadPath)) {
      Files.createDirectories(uploadPath);
    }

    // Generate unique filename
    String originalFilename = file.getOriginalFilename();
    String fileExtension = "";
    if (originalFilename != null && originalFilename.contains(".")) {
      fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
    }

    // Use UUID to prevent filename collisions and path traversal attacks
    String filename = UUID.randomUUID().toString() + fileExtension;
    Path filePath = uploadPath.resolve(filename);

    // Validate that the resolved path is within the upload directory (prevent path traversal)
    if (!filePath.normalize().startsWith(uploadPath.normalize())) {
      throw new IllegalArgumentException("Invalid file path");
    }

    // Save file
    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

    // Return relative path for storage in database
    return "avatars/" + filename;
  }

  public void deleteFile(String filePath) throws IOException {
    if (filePath == null || filePath.isEmpty()) {
      return;
    }

    // Extract filename from path (remove "avatars/" prefix if present)
    String filename;
    if (filePath.startsWith("avatars/")) {
      filename = filePath.substring("avatars/".length());
    } else {
      filename = filePath;
    }

    Path path = Paths.get(uploadDir, filename).normalize();
    Path uploadPath = Paths.get(uploadDir).normalize();

    // Validate that the resolved path is within the upload directory (prevent path traversal)
    if (!path.startsWith(uploadPath)) {
      return;
    }

    if (Files.exists(path)) {
      Files.delete(path);
    }
  }

  public Path loadFileAsPath(String filePath) {
    if (filePath == null || filePath.isEmpty()) {
      return null;
    }

    // Extract filename from path (remove "avatars/" prefix if present)
    String filename;
    if (filePath.startsWith("avatars/")) {
      filename = filePath.substring("avatars/".length());
    } else {
      filename = filePath;
    }

    // Construct the full path
    Path path = Paths.get(uploadDir, filename).normalize();
    Path uploadPath = Paths.get(uploadDir).normalize();

    // Validate that the resolved path is within the upload directory (prevent path traversal)
    if (!path.startsWith(uploadPath)) {
      return null;
    }

    return Files.exists(path) ? path : null;
  }
}

