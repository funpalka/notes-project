package ru.yandex.notes_service.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateNoteRequest(
        @NotBlank String title,
        String content,
        @NotBlank String author
) {
}