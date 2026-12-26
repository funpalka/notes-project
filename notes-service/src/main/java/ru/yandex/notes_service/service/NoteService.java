package ru.yandex.notes_service.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.notes_service.dto.CreateNoteRequest;
import ru.yandex.notes_service.dto.NoteStatsResponse;
import ru.yandex.notes_service.entity.Note;
import ru.yandex.notes_service.repository.NoteRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final MeterRegistry meterRegistry;


    @CacheEvict(value = "noteStats", allEntries = true)
    public Note create(String title, String content, String author) {
        Counter counter = meterRegistry.counter("notes.created");
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setAuthor(author);
        Note save = noteRepository.save(note);
        counter.increment();
        return save;
    }

    public Note getById(Long id) {
        return noteRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Note not found: " + id
                )
        );
    }

    public List<Note> getAll() {
        return noteRepository.findAll();
    }

    @CacheEvict(value = "noteStats", allEntries = true)
    public Note update(Long id, String title, String content, String author) {
        Note note = getById(id);
        note.setTitle(title);
        note.setContent(content);
        note.setAuthor(author);
        return noteRepository.save(note);
    }

    @CacheEvict(value = "noteStats", allEntries = true)
    public void delete(Long id) {
        Note byId = getById(id);
        noteRepository.delete(byId);
    }


    @Transactional
    @CacheEvict(value = "noteStats", allEntries = true)
    public List<Note> importNotes(List<CreateNoteRequest> requests) {
        List<Note> notes = new ArrayList<>();
        for (CreateNoteRequest request : requests) {
            notes.add(create(request.title(), request.content(), request.author()));

            if ("ROLLBACK_TEST".equals(request.title())) {
                throw new IllegalStateException("Testing transaction rollback");
            }
            // curl -i -X POST http://localhost:8080/notes/import -H "Content-Type: application/json" -d "[{\"title\":\"First note\",\"content\":\"Rollback check\",\"author\":\"Alex\"},{\"title\":\"ROLLBACK_TEST\",\"content\":\"Rollback check\",\"author\":\"Alex\"}]"
        }
        return notes;
    }

    @Cacheable(value = "noteStats", key = "#author")
    public NoteStatsResponse getStats(String author) {
        List<Note> all = getAll();
        long count = all.stream()
                .filter(note -> author.equals(note.getAuthor()))
                .count();
        Optional<Note> max = all.stream()
                .filter(note -> author.equals(note.getAuthor()))
                .max(Comparator.comparing(Note::getCreatedAt));

        Instant maxCreatedAt = max
                .map(Note::getCreatedAt)
                .orElse(null);
        return new NoteStatsResponse(author, count, maxCreatedAt);
    }
}