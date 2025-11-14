package com.vibenotes.controller;

import com.vibenotes.dto.CreateNoteRequest;
import com.vibenotes.dto.FileAttachmentResponse;
import com.vibenotes.dto.NoteResponse;
import com.vibenotes.dto.UpdateNoteRequest;
import com.vibenotes.entity.FileAttachment;
import com.vibenotes.entity.Note;
import com.vibenotes.entity.User;
import com.vibenotes.service.FileAttachmentService;
import com.vibenotes.service.NoteService;
import com.vibenotes.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.vibenotes.service.NoteFileStorageService;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "http://localhost:5173")
public class NoteController {

  @Autowired
  private NoteService noteService;

  @Autowired
  private UserService userService;

  @Autowired
  private FileAttachmentService fileAttachmentService;

  @Autowired
  private NoteFileStorageService noteFileStorageService;

  @PostMapping
  public ResponseEntity<?> createNote(@Valid @RequestBody CreateNoteRequest request, Authentication authentication) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      Note note = noteService.createNote(user, request.getTitle(), request.getContent());
      NoteResponse response = mapToNoteResponse(note);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to create note\"}");
    }
  }

  @GetMapping
  public ResponseEntity<List<NoteResponse>> getUserNotes(Authentication authentication) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      List<Note> notes = noteService.getUserNotes(user);
      List<NoteResponse> responses = notes.stream()
          .map(this::mapToNoteResponse)
          .collect(Collectors.toList());
      return ResponseEntity.ok(responses);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @GetMapping("/public/user/{userId}")
  public ResponseEntity<List<NoteResponse>> getPublicNotesByUser(
      @PathVariable Long userId,
      Authentication authentication
  ) {
    try {
      // Ensure user is authenticated
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User requestingUser = userService.findByUsername(username);
      
      // Get the target user
      User targetUser = userService.findById(userId);
      
      // Get public notes for the target user
      List<Note> notes = noteService.getPublicNotesByUser(targetUser);
      List<NoteResponse> responses = notes.stream()
          .map(this::mapToNoteResponse)
          .collect(Collectors.toList());
      return ResponseEntity.ok(responses);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ArrayList<>());
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getNote(@PathVariable Long id, Authentication authentication) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Allow access if note is public or owned by user
      Note note = noteService.getPublicOrOwnedNote(id, user);
      NoteResponse response = mapToNoteResponse(note);
      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("{\"message\": \"Note not found\"}");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateNote(
      @PathVariable Long id,
      @Valid @RequestBody UpdateNoteRequest request,
      Authentication authentication
  ) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Only owner can update note (getNoteByIdAndUser ensures ownership)
      Note note = noteService.updateNote(id, user, request.getTitle(), request.getContent(), request.getIsPublic());
      NoteResponse response = mapToNoteResponse(note);
      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("{\"message\": \"Note not found\"}");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to update note\"}");
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteNote(@PathVariable Long id, Authentication authentication) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Only owner can delete note (deleteNote ensures ownership)
      noteService.deleteNote(id, user);
      return ResponseEntity.ok().body("{\"message\": \"Note deleted successfully\"}");
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("{\"message\": \"Note not found\"}");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to delete note\"}");
    }
  }

  @PostMapping("/{id}/attachments")
  public ResponseEntity<?> uploadAttachment(
      @PathVariable Long id,
      @RequestParam("file") MultipartFile file,
      Authentication authentication
  ) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Only owner can upload attachments (getNoteByIdAndUser ensures ownership)
      Note note = noteService.getNoteByIdAndUser(id, user);
      
      FileAttachment attachment = fileAttachmentService.uploadFile(note, file);
      FileAttachmentResponse response = mapToFileAttachmentResponse(attachment);
      return ResponseEntity.status(HttpStatus.CREATED).body(response);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body("{\"message\": \"" + e.getMessage() + "\"}");
    } catch (IOException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to upload file\"}");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to upload file\"}");
    }
  }

  @DeleteMapping("/{id}/attachments/{attachmentId}")
  public ResponseEntity<?> deleteAttachment(
      @PathVariable Long id,
      @PathVariable Long attachmentId,
      Authentication authentication
  ) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Only owner can delete attachments (getNoteByIdAndUser ensures ownership)
      Note note = noteService.getNoteByIdAndUser(id, user);
      fileAttachmentService.deleteAttachment(attachmentId, note);
      return ResponseEntity.ok().body("{\"message\": \"Attachment deleted successfully\"}");
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("{\"message\": \"" + e.getMessage() + "\"}");
    } catch (IOException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to delete attachment\"}");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("{\"message\": \"Failed to delete attachment\"}");
    }
  }

  @GetMapping("/{id}/attachments/{attachmentId}/download")
  public ResponseEntity<Resource> downloadAttachment(
      @PathVariable Long id,
      @PathVariable Long attachmentId,
      Authentication authentication
  ) {
    try {
      String username = ((UserDetails) authentication.getPrincipal()).getUsername();
      User user = userService.findByUsername(username);
      // Allow download if note is public or owned by user
      Note note = noteService.getPublicOrOwnedNote(id, user);
      FileAttachment attachment = fileAttachmentService.getAttachmentByIdAndNote(attachmentId, note);
      
      Path filePath = noteFileStorageService.loadFileAsPath(attachment.getFilePath());
      if (filePath == null || !filePath.toFile().exists()) {
        return ResponseEntity.notFound().build();
      }

      Resource resource = new UrlResource(filePath.toUri());
      if (!resource.exists() || !resource.isReadable()) {
        return ResponseEntity.notFound().build();
      }

      // Determine content type
      String contentType = attachment.getContentType();
      if (contentType == null || contentType.isEmpty()) {
        contentType = "application/octet-stream";
      }

      return ResponseEntity.ok()
          .contentType(MediaType.parseMediaType(contentType))
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getOriginalFilename() + "\"")
          .body(resource);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.notFound().build();
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  private NoteResponse mapToNoteResponse(Note note) {
    NoteResponse response = new NoteResponse();
    response.setId(note.getId());
    response.setTitle(note.getTitle());
    response.setContent(note.getContent());
    response.setUserId(note.getUser().getId());
    response.setUsername(note.getUser().getUsername());
    response.setIsPublic(note.getIsPublic() != null ? note.getIsPublic() : false);
    if (note.getCreatedAt() != null) {
      response.setCreatedAt(note.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
    if (note.getUpdatedAt() != null) {
      response.setUpdatedAt(note.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
    
    // Map file attachments
    try {
      List<FileAttachment> attachments = fileAttachmentService.getNoteAttachments(note);
      List<FileAttachmentResponse> attachmentResponses = attachments.stream()
          .map(this::mapToFileAttachmentResponse)
          .collect(Collectors.toList());
      response.setAttachments(attachmentResponses);
    } catch (Exception e) {
      response.setAttachments(new ArrayList<>());
    }
    
    return response;
  }

  private FileAttachmentResponse mapToFileAttachmentResponse(FileAttachment attachment) {
    FileAttachmentResponse response = new FileAttachmentResponse();
    response.setId(attachment.getId());
    response.setOriginalFilename(attachment.getOriginalFilename());
    response.setStoredFilename(attachment.getStoredFilename());
    response.setFilePath(attachment.getFilePath());
    response.setFileSize(attachment.getFileSize());
    response.setContentType(attachment.getContentType());
    if (attachment.getCreatedAt() != null) {
      response.setCreatedAt(attachment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
    return response;
  }
}
