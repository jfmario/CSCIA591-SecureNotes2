package com.vibenotes.dto;

public class FileAttachmentResponse {

  private Long id;
  private String originalFilename;
  private String storedFilename;
  private String filePath;
  private Long fileSize;
  private String contentType;
  private String createdAt;

  public FileAttachmentResponse() {
  }

  public FileAttachmentResponse(Long id, String originalFilename, String storedFilename, String filePath, Long fileSize, String contentType, String createdAt) {
    this.id = id;
    this.originalFilename = originalFilename;
    this.storedFilename = storedFilename;
    this.filePath = filePath;
    this.fileSize = fileSize;
    this.contentType = contentType;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getOriginalFilename() {
    return originalFilename;
  }

  public void setOriginalFilename(String originalFilename) {
    this.originalFilename = originalFilename;
  }

  public String getStoredFilename() {
    return storedFilename;
  }

  public void setStoredFilename(String storedFilename) {
    this.storedFilename = storedFilename;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public Long getFileSize() {
    return fileSize;
  }

  public void setFileSize(Long fileSize) {
    this.fileSize = fileSize;
  }

  public String getContentType() {
    return contentType;
  }

  public void setContentType(String contentType) {
    this.contentType = contentType;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }
}

