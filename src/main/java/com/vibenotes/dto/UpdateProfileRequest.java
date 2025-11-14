package com.vibenotes.dto;

import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

  @Size(max = 500, message = "Description must be at most 500 characters")
  private String description;

  public UpdateProfileRequest() {
  }

  public UpdateProfileRequest(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}

