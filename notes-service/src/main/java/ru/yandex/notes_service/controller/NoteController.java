package ru.yandex.notes_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.notes_service.dto.CreateNoteRequest;
import ru.yandex.notes_service.dto.NoteStatsResponse;
import ru.yandex.notes_service.entity.Note;
import ru.yandex.notes_service.service.NoteService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    // POST /notes

    @PostMapping
    public ResponseEntity<Note> create(
            @Valid @RequestBody CreateNoteRequest request,
            Authentication authentication
    ) {
        String author = authentication.getName();
        Note note = noteService.create(request.title(), request.content(), author);
        URI uri = URI.create("/notes/" + note.getId());
        return ResponseEntity.created(uri).body(note);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> update(
            @PathVariable Long id,
            @Valid @RequestBody CreateNoteRequest request,
            Authentication authentication
    ) {
        String author = authentication.getName();
        return ResponseEntity.ok(
                noteService.update(id, request.title(), request.content(), author)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        noteService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getById(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<Note>> getAll() {
        return ResponseEntity.ok(noteService.getAll());
    }

    @PostMapping("/import")
    public ResponseEntity<List<Note>> importNotes(
            @Valid @RequestBody List<@Valid CreateNoteRequest> requests,
            Authentication authentication
    ) {
        List<Note> notes = noteService.importNotes(
                requests,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(notes);
    }

    @GetMapping("/stats")
    public ResponseEntity<NoteStatsResponse> getStats(
            @RequestParam String author
    ) {
        return ResponseEntity.ok(noteService.getStats(author));
    }
}