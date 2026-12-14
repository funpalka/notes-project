package ru.yandex.notes_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.notes_service.entity.Note;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

}
