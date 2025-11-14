package com.vibenotes.repository;

import com.vibenotes.entity.FileAttachment;
import com.vibenotes.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileAttachmentRepository extends JpaRepository<FileAttachment, Long> {
  @Query("SELECT f FROM FileAttachment f JOIN FETCH f.note n WHERE f.note = :note")
  List<FileAttachment> findByNote(@Param("note") Note note);

  @Query("SELECT f FROM FileAttachment f JOIN FETCH f.note n WHERE f.id = :id AND f.note = :note")
  Optional<FileAttachment> findByIdAndNote(@Param("id") Long id, @Param("note") Note note);

  @Modifying
  @Query("DELETE FROM FileAttachment f WHERE f.id = :id AND f.note = :note")
  void deleteByIdAndNote(@Param("id") Long id, @Param("note") Note note);

  @Modifying
  @Query("DELETE FROM FileAttachment f WHERE f.note = :note")
  void deleteByNote(@Param("note") Note note);
}

