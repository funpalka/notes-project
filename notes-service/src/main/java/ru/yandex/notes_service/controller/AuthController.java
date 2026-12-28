package ru.yandex.notes_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.notes_service.dto.AuthRequest;
import ru.yandex.notes_service.dto.AuthResponse;
import ru.yandex.notes_service.security.InMemoryAuthService;
import ru.yandex.notes_service.security.JwtService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final InMemoryAuthService authService;
    private final JwtService jwtService;

    @PostMapping("/token")
    public ResponseEntity<AuthResponse> token(@RequestBody AuthRequest request) {
        if (!authService.isValid(request.username(), request.password())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        return ResponseEntity.ok(
                new AuthResponse(jwtService.generateToken(request.username()))
        );
    }
}