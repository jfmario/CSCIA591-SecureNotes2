package com.vibenotes.dto;

import java.util.List;

public class NoteResponse {

  private Long id;
  private String title;
  private String content;
  private String createdAt;
  private String updatedAt;
  private Long userId;
  private String username;
  private Boolean isPublic;
  private List<FileAttachmentResponse> attachments;

  public NoteResponse() {
  }

  public NoteResponse(Long id, String title, String content, String createdAt, String updatedAt, Long userId, String username, Boolean isPublic, List<FileAttachmentResponse> attachments) {
    this.id = id;
    this.title = title;
    this.content = content;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.userId = userId;
    this.username = username;
    this.isPublic = isPublic;
    this.attachments = attachments;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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

  public String getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }

  public String getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(String updatedAt) {
    this.updatedAt = updatedAt;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public List<FileAttachmentResponse> getAttachments() {
    return attachments;
  }

  public void setAttachments(List<FileAttachmentResponse> attachments) {
    this.attachments = attachments;
  }

  public Boolean getIsPublic() {
    return isPublic;
  }

  public void setIsPublic(Boolean isPublic) {
    this.isPublic = isPublic;
  }
}
