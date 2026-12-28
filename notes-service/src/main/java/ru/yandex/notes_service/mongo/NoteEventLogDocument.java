package ru.yandex.notes_service.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("note_event_log")
public class NoteEventLogDocument {

    @Id
    private UUID eventId;

    private String type;
    private Long noteId;
    private String author;
    private Instant occurredAt;
    private String traceId;
    private Integer partition;
    private Long offset;
}