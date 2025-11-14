package com.vibenotes.service;

import com.vibenotes.entity.FileAttachment;
import com.vibenotes.entity.Note;
import com.vibenotes.repository.FileAttachmentRepository;
import com.vibenotes.service.NoteFileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class FileAttachmentService {

  private final FileAttachmentRepository fileAttachmentRepository;
  private final NoteFileStorageService noteFileStorageService;

  @Autowired
  public FileAttachmentService(FileAttachmentRepository fileAttachmentRepository, NoteFileStorageService noteFileStorageService) {
    this.fileAttachmentRepository = fileAttachmentRepository;
    this.noteFileStorageService = noteFileStorageService;
  }

  public FileAttachment uploadFile(Note note, MultipartFile file) throws IOException {
    String filePath = noteFileStorageService.storeFile(file, note.getId());
    
    FileAttachment attachment = new FileAttachment();
    attachment.setOriginalFilename(file.getOriginalFilename());
    attachment.setStoredFilename(filePath.substring(filePath.lastIndexOf("/") + 1));
    attachment.setFilePath(filePath);
    attachment.setFileSize(file.getSize());
    attachment.setContentType(file.getContentType());
    attachment.setNote(note);
    
    return fileAttachmentRepository.save(attachment);
  }

  public List<FileAttachment> getNoteAttachments(Note note) {
    return fileAttachmentRepository.findByNote(note);
  }

  public FileAttachment getAttachmentByIdAndNote(Long id, Note note) {
    return fileAttachmentRepository.findByIdAndNote(id, note)
        .orElseThrow(() -> new IllegalArgumentException("File attachment not found"));
  }

  public void deleteAttachment(Long id, Note note) throws IOException {
    FileAttachment attachment = getAttachmentByIdAndNote(id, note);
    noteFileStorageService.deleteFile(attachment.getFilePath());
    fileAttachmentRepository.deleteByIdAndNote(id, note);
  }

  public void deleteAllNoteAttachments(Note note) throws IOException {
    List<FileAttachment> attachments = getNoteAttachments(note);
    for (FileAttachment attachment : attachments) {
      noteFileStorageService.deleteFile(attachment.getFilePath());
    }
    fileAttachmentRepository.deleteByNote(note);
  }
}

