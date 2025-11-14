package com.vibenotes.controller;

import com.vibenotes.dto.UserProfileResponse;
import com.vibenotes.entity.User;
import com.vibenotes.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UsersController {

  @Autowired
  private UserService userService;

  @GetMapping
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
    try {
      List<User> users = userService.findAllUsers();
      List<UserProfileResponse> responses = users.stream()
          .map(this::mapToUserProfileResponse)
          .collect(Collectors.toList());
      return ResponseEntity.ok(responses);
    } catch (Exception e) {
      return ResponseEntity.internalServerError().build();
    }
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<UserProfileResponse> getUserById(@PathVariable Long id) {
    try {
      User user = userService.findById(id);
      UserProfileResponse response = mapToUserProfileResponse(user);
      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.notFound().build();
    } catch (Exception e) {
      return ResponseEntity.internalServerError().build();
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

