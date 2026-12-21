package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.LoginRequest;
import com.projet_agile.agile_project_manager.dto.request.RegisterRequest;
import com.projet_agile.agile_project_manager.dto.response.AuthResponse;
import com.projet_agile.agile_project_manager.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Inscription d'un nouvel utilisateur -> renvoie un token JWT (201 Created)
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.debug("POST /api/auth/register");
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Connexion d'un utilisateur existant -> renvoie un token JWT (200 OK)
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.debug("POST /api/auth/login");
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
