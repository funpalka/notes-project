package ru.yandex.notes_service.kafka;

public record NoteChangedDomainEvent(
        String type,
        Long noteId,
        String author,
        String traceId
) {
}