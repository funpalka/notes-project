package ru.yandex.notes_service.dto;


import java.time.LocalDateTime;

public class PingDto {

    private String status;
    private LocalDateTime time;

    public PingDto(String status, LocalDateTime time) {
        this.status = status;
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
