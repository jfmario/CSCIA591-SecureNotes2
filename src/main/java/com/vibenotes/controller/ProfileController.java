package com.vibenotes.controller;

import com.vibenotes.dto.UpdateProfileRequest;
import com.vibenotes.dto.UserProfileResponse;
import com.vibenotes.entity.User;
import com.vibenotes.service.FileStorageService;
import com.vibenotes.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class ProfileController {

  @Autowired
  private UserService userService;

  @Autowired
  private FileStorageService fileStorageService;

  @GetMapping("/me")
  public ResponseEntity<UserProfileResponse> getMyProfile(Authentication authentication) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      UserProfileResponse response = mapToUserProfileResponse(user);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PutMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<?> updateProfile(
      Authentication authentication,
      @RequestPart(value = "description", required = false) String description,
      @RequestPart(value = "avatar", required = false) MultipartFile avatar
  ) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);

      String avatarPath = null;

      // Handle avatar upload
      if (avatar != null && !avatar.isEmpty()) {
        try {
          // Delete old avatar if exists
          if (user.getAvatarPath() != null) {
            fileStorageService.deleteFile(user.getAvatarPath());
          }
          // Store new avatar
          avatarPath = fileStorageService.storeFile(avatar, username);
        } catch (IllegalArgumentException e) {
          return ResponseEntity.status(HttpStatus.BAD_REQUEST)
              .body("{\"message\": \"" + e.getMessage() + "\"}");
        } catch (IOException e) {
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
              .body("{\"message\": \"Failed to upload avatar\"}");
        }
      }

      // Update profile
      user = userService.updateProfile(username, description, avatarPath);
      UserProfileResponse response = mapToUserProfileResponse(user);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to update profile\"}");
    }
  }

  private UserProfileResponse mapToUserProfileResponse(User user) {
    UserProfileResponse response = new UserProfileResponse();
    response.setId(user.getId());
    response.setUsername(user.getUsername());
    response.setDescription(user.getDescription());
    response.setAvatarPath(user.getAvatarPath());
    if (user.getCreatedAt() != null) {
      response.setCreatedAt(user.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
    return response;
  }
}
