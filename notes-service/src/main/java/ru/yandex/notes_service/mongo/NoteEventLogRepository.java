package ru.yandex.notes_service.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface NoteEventLogRepository extends MongoRepository<NoteEventLogDocument, UUID> {
}