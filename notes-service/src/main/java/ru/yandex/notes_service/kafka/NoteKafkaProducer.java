package ru.yandex.notes_service.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NoteKafkaProducer {

    private final KafkaTemplate<String, NoteEvent> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNoteChanged(NoteChangedDomainEvent domainEvent) {
        NoteEvent event = new NoteEvent(
                UUID.randomUUID(),
                domainEvent.type(),
                domainEvent.noteId(),
                domainEvent.author(),
                Instant.now()
        );

        kafkaTemplate.send(
                MessageBuilder.withPayload(event)
                        .setHeader(KafkaHeaders.TOPIC, "note-events")
                        .setHeader(KafkaHeaders.KEY, String.valueOf(domainEvent.noteId()))
                        .setHeader("traceId", domainEvent.traceId())
                        .build()
        );
    }
}