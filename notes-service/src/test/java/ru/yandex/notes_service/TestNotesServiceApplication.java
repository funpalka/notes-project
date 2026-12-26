package ru.yandex.notes_service;

import org.springframework.boot.SpringApplication;

public class TestNotesServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(NotesServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
