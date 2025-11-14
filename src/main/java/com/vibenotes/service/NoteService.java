package com.vibenotes.service;

import com.vibenotes.entity.Note;
import com.vibenotes.entity.User;
import com.vibenotes.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class NoteService {

  private final NoteRepository noteRepository;
  private final FileAttachmentService fileAttachmentService;

  @Autowired
  public NoteService(NoteRepository noteRepository, FileAttachmentService fileAttachmentService) {
    this.noteRepository = noteRepository;
    this.fileAttachmentService = fileAttachmentService;
  }

  public Note createNote(User user, String title, String content) {
    Note note = new Note();
    note.setTitle(title);
    note.setContent(content != null ? content : "");
    note.setUser(user);
    note.setIsPublic(false); // Default to private
    Note savedNote = noteRepository.save(note);
    // Fetch the note again with user relationship loaded
    return noteRepository.findByIdAndUser(savedNote.getId(), user)
        .orElse(savedNote);
  }

  public List<Note> getUserNotes(User user) {
    return noteRepository.findByUserOrderByUpdatedAtDesc(user);
  }

  public Note getNoteByIdAndUser(Long id, User user) {
    return noteRepository.findByIdAndUser(id, user)
        .orElseThrow(() -> new IllegalArgumentException("Note not found"));
  }

  public Note getNoteById(Long id) {
    return noteRepository.findByIdWithUser(id)
        .orElseThrow(() -> new IllegalArgumentException("Note not found"));
  }

  public Note getPublicOrOwnedNote(Long id, User user) {
    Note note = getNoteById(id);
    // Check if note is public or owned by the user
    if (!note.getIsPublic() && !note.getUser().getId().equals(user.getId())) {
      throw new IllegalArgumentException("Note not found or not accessible");
    }
    return note;
  }

  public List<Note> getPublicNotesByUser(User user) {
    return noteRepository.findPublicNotesByUser(user);
  }

  public Note updateNote(Long id, User user, String title, String content, Boolean isPublic) {
    Note note = getNoteByIdAndUser(id, user);
    if (title != null) {
      note.setTitle(title);
    }
    if (content != null) {
      note.setContent(content);
    }
    if (isPublic != null) {
      note.setIsPublic(isPublic);
    }
    Note updatedNote = noteRepository.save(note);
    // Fetch the note again with user relationship loaded
    return noteRepository.findByIdAndUser(updatedNote.getId(), user)
        .orElse(updatedNote);
  }

  public void deleteNote(Long id, User user) {
    Note note = getNoteByIdAndUser(id, user);
    try {
      // Delete all file attachments associated with the note
      fileAttachmentService.deleteAllNoteAttachments(note);
    } catch (IOException e) {
      // Log error but continue with note deletion
      System.err.println("Error deleting note attachments: " + e.getMessage());
    }
    noteRepository.deleteByIdAndUser(id, user);
  }
}

