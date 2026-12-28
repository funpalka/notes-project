package ru.yandex.notes_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoteDomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void publish(String type, Long noteId, String author, String traceId) {
        applicationEventPublisher.publishEvent(
                new NoteChangedDomainEvent(type, noteId, author, traceId)
        );
    }
}