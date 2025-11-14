package com.vibenotes.repository;

import com.vibenotes.entity.Note;
import com.vibenotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
  @Query("SELECT n FROM Note n JOIN FETCH n.user WHERE n.user = :user ORDER BY n.updatedAt DESC")
  List<Note> findByUserOrderByUpdatedAtDesc(@Param("user") User user);

  @Query("SELECT n FROM Note n JOIN FETCH n.user WHERE n.id = :id AND n.user = :user")
  Optional<Note> findByIdAndUser(@Param("id") Long id, @Param("user") User user);

  @Query("SELECT n FROM Note n JOIN FETCH n.user WHERE n.id = :id")
  Optional<Note> findByIdWithUser(@Param("id") Long id);

  @Query("SELECT n FROM Note n JOIN FETCH n.user WHERE n.user = :user AND n.isPublic = true ORDER BY n.updatedAt DESC")
  List<Note> findPublicNotesByUser(@Param("user") User user);

  @Modifying
  @Query("DELETE FROM Note n WHERE n.id = :id AND n.user = :user")
  void deleteByIdAndUser(@Param("id") Long id, @Param("user") User user);
}

