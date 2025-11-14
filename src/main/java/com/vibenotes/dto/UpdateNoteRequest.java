package com.vibenotes.dto;

import jakarta.validation.constraints.Size;

public class UpdateNoteRequest {

  @Size(max = 200, message = "Title must be at most 200 characters")
  private String title;

  @Size(max = 10000, message = "Content must be at most 10000 characters")
  private String content;

  private Boolean isPublic;

  public UpdateNoteRequest() {
  }

  public UpdateNoteRequest(String title, String content, Boolean isPublic) {
    this.title = title;
    this.content = content;
    this.isPublic = isPublic;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public Boolean getIsPublic() {
    return isPublic;
  }

  public void setIsPublic(Boolean isPublic) {
    this.isPublic = isPublic;
  }
}

