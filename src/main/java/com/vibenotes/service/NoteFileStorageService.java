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
public class NoteFileStorageService {

  @Value("${file.note-attachments-dir:uploads/notes}")
  private String uploadDir;

  private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
  private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
      "image/jpeg",
      "image/jpg",
      "image/png",
      "image/gif",
      "image/webp",
      "application/pdf",
      "text/plain",
      "text/csv",
      "application/msword",
      "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
      "application/vnd.ms-excel",
      "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
      "application/vnd.ms-powerpoint",
      "application/vnd.openxmlformats-officedocument.presentationml.presentation",
      "application/zip",
      "application/x-zip-compressed"
  );

  public String storeFile(MultipartFile file, Long noteId) throws IOException {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("File is empty");
    }

    // Validate file size
    if (file.getSize() > MAX_FILE_SIZE) {
      throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
    }

    // Validate content type
    String contentType = file.getContentType();
    if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
      throw new IllegalArgumentException("Invalid file type. Allowed types: images, PDF, Office documents, text files, and ZIP archives");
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
    return "notes/" + filename;
  }

  public void deleteFile(String filePath) throws IOException {
    if (filePath == null || filePath.isEmpty()) {
      return;
    }

    // Extract filename from path (remove "notes/" prefix if present)
    String filename;
    if (filePath.startsWith("notes/")) {
      filename = filePath.substring("notes/".length());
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

    // Extract filename from path (remove "notes/" prefix if present)
    String filename;
    if (filePath.startsWith("notes/")) {
      filename = filePath.substring("notes/".length());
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

  public long getMaxFileSize() {
    return MAX_FILE_SIZE;
  }
}

