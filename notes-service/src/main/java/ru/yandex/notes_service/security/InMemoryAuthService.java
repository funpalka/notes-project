package ru.yandex.notes_service.security;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class InMemoryAuthService {

    private final Map<String, String> users = Map.of(
            "alex", "password1",
            "ivan", "password2"
    );

    public boolean isValid(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }
}