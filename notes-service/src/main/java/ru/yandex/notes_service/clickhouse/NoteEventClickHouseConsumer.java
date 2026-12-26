package ru.yandex.notes_service.clickhouse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.notes_service.kafka.NoteEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoteEventClickHouseConsumer {

    private final JdbcTemplate clickHouseJdbcTemplate;

    @KafkaListener(
            topics = "note-events",
            groupId = "note-events-clickhouse"
    )
    public void consume(NoteEvent event, @Header(name = "traceId", required = false) String traceId) {
        clickHouseJdbcTemplate.update("""
                INSERT INTO note_events
                (event_id, type, note_id, author, occurred_at, trace_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                event.eventId(),
                event.type(),
                event.noteId(),
                event.author(),
                event.occurredAt(),
                traceId
        );
    }
}