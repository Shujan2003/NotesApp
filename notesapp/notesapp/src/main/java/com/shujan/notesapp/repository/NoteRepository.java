package com.shujan.notesapp.repository;

import com.shujan.notesapp.model.Note;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NoteRepository extends MongoRepository<Note, String> {
  List<Note> findByUserId(String userId);
  List<Note> findByTitleContainingIgnoreCase(String title);

}
