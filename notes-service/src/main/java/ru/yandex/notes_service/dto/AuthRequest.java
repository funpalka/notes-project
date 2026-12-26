package ru.yandex.notes_service.dto;

public record AuthRequest(
        String username,
        String password
) {
}