package ru.yandex.notes_service.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.notes_service.dto.CreateNoteRequest;
import ru.yandex.notes_service.dto.NoteStatsResponse;
import ru.yandex.notes_service.entity.Note;
import ru.yandex.notes_service.kafka.NoteDomainEventPublisher;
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
    private final NoteDomainEventPublisher noteDomainEventPublisher;


    @CacheEvict(value = "noteStats", allEntries = true)
    @Transactional
    public Note create(String title, String content, String author) {
        Counter counter = meterRegistry.counter("notes.created");

        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setAuthor(author);

        Note saved = noteRepository.save(note);
        counter.increment();

        noteDomainEventPublisher.publish("CREATED", saved.getId(), saved.getAuthor(), MDC.get("traceId"));
        return saved;
    }

    @CacheEvict(value = "noteStats", allEntries = true)
    @Transactional
    public Note update(Long id, String title, String content, String currentUser) {
        Note note = getById(id);
        ensureOwner(note, currentUser);

        note.setTitle(title);
        note.setContent(content);

        Note saved = noteRepository.save(note);
        noteDomainEventPublisher.publish("UPDATED", saved.getId(), saved.getAuthor(), MDC.get("traceId"));
        return saved;
    }

    @CacheEvict(value = "noteStats", allEntries = true)
    @Transactional
    public void delete(Long id, String currentUser) {
        Note note = getById(id);
        ensureOwner(note, currentUser);

        Long noteId = note.getId();
        String author = note.getAuthor();

        noteRepository.delete(note);
        noteDomainEventPublisher.publish("DELETED", noteId, author, MDC.get("traceId"));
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


    @Transactional
    @CacheEvict(value = "noteStats", allEntries = true)
    public List<Note> importNotes(
            List<CreateNoteRequest> requests,
            String currentUser
    ) {
        List<Note> notes = new ArrayList<>();

        for (CreateNoteRequest request : requests) {
            notes.add(create(
                    request.title(),
                    request.content(),
                    currentUser
            ));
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

    private void ensureOwner(Note note, String currentUser) {
        if (!note.getAuthor().equals(currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Вы не можете редактировать чужую заметку");
        }
    }
}