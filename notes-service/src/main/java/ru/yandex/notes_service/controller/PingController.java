package ru.yandex.notes_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.notes_service.dto.PingDto;

import java.time.LocalDateTime;

@RestController
public class PingController {

    @GetMapping("/ping")
    public PingDto ping() {
        return new PingDto("UP", LocalDateTime.now());
    }

}
