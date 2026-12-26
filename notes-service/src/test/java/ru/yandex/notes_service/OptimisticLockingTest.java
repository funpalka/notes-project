package ru.yandex.notes_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.yandex.notes_service.entity.Note;
import ru.yandex.notes_service.repository.NoteRepository;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
class OptimisticLockingTest {

    @Autowired
    private NoteRepository noteRepository;

    @Test
    void shouldDetectConcurrentUpdate() throws InterruptedException {
        Note note = new Note();
        note.setTitle("title");
        note.setContent("content");
        note.setAuthor("author");

        Note saved = noteRepository.saveAndFlush(note);

        System.out.println("Saved id: " + saved.getId() + ". Version: " + saved.getVersion());


        CountDownLatch bothRead = new CountDownLatch(2);
        CountDownLatch firstSaved = new CountDownLatch(1);
        AtomicReference<Throwable> errorFromB = new AtomicReference<>();
        AtomicReference<Throwable> unexpectedError = new AtomicReference<>();

        Thread threadA = new Thread(() -> {
            Note noteA = noteRepository.findById(saved.getId())
                    .orElseThrow();

            System.out.println("Thread A read version: " + noteA.getVersion());

            bothRead.countDown();
            try {
                boolean bothReady = bothRead.await(5, TimeUnit.SECONDS);

                if (!bothReady) {
                    unexpectedError.set(
                            new AssertionError("Both threads did not read the note in time")
                    );
                    return;
                }
                noteA.setTitle("Updated by A");

                noteRepository.saveAndFlush(noteA);

                System.out.println("Thread A saved successfully");

                firstSaved.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        });

        Thread threadB = new Thread(() -> {
            Note noteB = noteRepository.findById(saved.getId())
                    .orElseThrow();

            System.out.println("Thread B read version: " + noteB.getVersion());

            bothRead.countDown();
            try {
                boolean bothReady = bothRead.await(5, TimeUnit.SECONDS);

                if (!bothReady) {
                    unexpectedError.set(
                            new AssertionError("Both threads did not read the note in time")
                    );
                    return;
                }
                System.out.println("Thread B continues");
                boolean savedInTime = firstSaved.await(5, TimeUnit.SECONDS);

                if (!savedInTime) {
                    unexpectedError.set(
                            new AssertionError("Thread A did not finish saving in time")
                    );
                    return;
                }

                try {
                    noteB.setTitle("Updated by B");
                    noteRepository.saveAndFlush(noteB);
                    System.out.println("Thread B saved successfully");
                } catch (ObjectOptimisticLockingFailureException e) {
                    errorFromB.set(e);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        });

        threadA.start();
        threadB.start();

        threadA.join();
        threadB.join();


        assertNull(unexpectedError.get());
        assertInstanceOf(
                ObjectOptimisticLockingFailureException.class,
                errorFromB.get()
        );

        Note actual = noteRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals("Updated by A", actual.getTitle());
        assertEquals(1L, actual.getVersion());

    }
}