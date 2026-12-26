package ru.yandex.notes_service.mongo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import ru.yandex.notes_service.kafka.NoteEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoteEventMongoConsumer {

    private final NoteEventLogRepository repository;

    @KafkaListener(
            topics = "note-events",
            groupId = "note-events-mongo"
    )
    public void consume(
            NoteEvent event,
            @Header(name = "traceId", required = false) String traceId,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        try {
            repository.insert(NoteEventLogDocument.builder()
                    .eventId(event.eventId())
                    .type(event.type())
                    .noteId(event.noteId())
                    .author(event.author())
                    .occurredAt(event.occurredAt())
                    .traceId(traceId)
                    .partition(partition)
                    .offset(offset)
                    .build());

        } catch (DuplicateKeyException e) {
            log.info("Duplicate event ignored: {}", event.eventId());
        }
    }
}