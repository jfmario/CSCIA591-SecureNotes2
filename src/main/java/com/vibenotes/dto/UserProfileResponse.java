package com.vibenotes.dto;

public class UserProfileResponse {

  private Long id;
  private String username;
  private String description;
  private String avatarPath;
  private String createdAt;

  public UserProfileResponse() {
  }

  public UserProfileResponse(Long id, String username, String description, String avatarPath, String createdAt) {
    this.id = id;
    this.username = username;
    this.description = description;
    this.avatarPath = avatarPath;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getAvatarPath() {
    return avatarPath;
  }

  public void setAvatarPath(String avatarPath) {
    this.avatarPath = avatarPath;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }
}

