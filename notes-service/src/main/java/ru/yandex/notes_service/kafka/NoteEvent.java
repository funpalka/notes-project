package ru.yandex.notes_service.kafka;

import java.time.Instant;
import java.util.UUID;

public record NoteEvent(
        UUID eventId,
        String type,
        Long noteId,
        String author,
        Instant occurredAt
) {
}