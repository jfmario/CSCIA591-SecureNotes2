package com.vibenotes.controller;

import com.vibenotes.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:5173")
public class FileController {

  @Autowired
  private FileStorageService fileStorageService;

  @GetMapping("/avatars/**")
  public ResponseEntity<Resource> getAvatar(HttpServletRequest request) {
    try {
      // Extract the path after /api/files/
      String requestPath = request.getRequestURI();
      String pathPrefix = "/api/files/";
      
      if (!requestPath.startsWith(pathPrefix)) {
        return ResponseEntity.badRequest().build();
      }
      
      // Get the path after /api/files/ (e.g., "avatars/filename.jpg")
      String filePath = requestPath.substring(pathPrefix.length());
      
      if (filePath == null || filePath.isEmpty()) {
        return ResponseEntity.badRequest().build();
      }
      
      Path file = fileStorageService.loadFileAsPath(filePath);
      if (file == null || !file.toFile().exists()) {
        return ResponseEntity.notFound().build();
      }

      Resource resource = new UrlResource(file.toUri());
      if (!resource.exists() || !resource.isReadable()) {
        return ResponseEntity.notFound().build();
      }

      // Determine content type
      String contentType = determineContentType(file);

      return ResponseEntity.ok()
          .contentType(MediaType.parseMediaType(contentType))
          .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
          .body(resource);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  private String determineContentType(Path filePath) {
    String fileName = filePath.getFileName().toString().toLowerCase();
    if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
      return "image/jpeg";
    } else if (fileName.endsWith(".png")) {
      return "image/png";
    } else if (fileName.endsWith(".gif")) {
      return "image/gif";
    } else if (fileName.endsWith(".webp")) {
      return "image/webp";
    }
    return "application/octet-stream";
  }
}
