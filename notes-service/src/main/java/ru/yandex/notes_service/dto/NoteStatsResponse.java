package ru.yandex.notes_service.dto;

import java.time.Instant;

public record NoteStatsResponse(
        String author,
        long count,
        Instant latestCreatedAt) {
}