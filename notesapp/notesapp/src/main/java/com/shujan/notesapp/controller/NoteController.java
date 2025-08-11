package com.shujan.notesapp.controller;

import com.shujan.notesapp.model.Note;
import com.shujan.notesapp.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin("*")
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    // Create a new note (userId must be in note.userId)
    @PostMapping
    public Note createNote(@RequestBody Note note) {
        note.setCreatedAt(Instant.now().toString());
        return noteRepository.save(note);
    }

    // Get all notes of a specific user
    @GetMapping("/user/{userId}")
    public List<Note> getNotesByUser(@PathVariable String userId) {
        return noteRepository.findByUserId(userId);
    }
    @GetMapping("/search")
    public List<Note> searchNotes(@RequestParam String title) {
        return noteRepository.findByTitleContainingIgnoreCase(title);
    }

    // Get a note by its ID
    @GetMapping("/{id}")
    public Note getNoteById(@PathVariable String id) {
        return noteRepository.findById(id).orElse(null);
    }

    // Update a note (only if owned by user)
    @PutMapping("/{userId}/{noteId}")
    public Note updateNote(@PathVariable String userId, @PathVariable String noteId, @RequestBody Note updatedNote) {
        return noteRepository.findById(noteId).map(note -> {
            if (!note.getUserId().equals(userId)) return null; // deny edit
            note.setTitle(updatedNote.getTitle());
            note.setContent(updatedNote.getContent());
            return noteRepository.save(note);
        }).orElse(null);
    }

    // Delete a note (only if owned by user)
    @DeleteMapping("/{userId}/{noteId}")
    public String deleteNote(@PathVariable String userId, @PathVariable String noteId) {
        return noteRepository.findById(noteId).map(note -> {
            if (!note.getUserId().equals(userId)) return "Unauthorized";
            noteRepository.deleteById(noteId);
            return "Note deleted";
        }).orElse("Note not found");
    }

    // 🛠 Optional: Get all notes (for admin/testing/debug)
    @GetMapping
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }
}
