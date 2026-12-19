package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.LoginRequest;
import com.projet_agile.agile_project_manager.dto.request.RegisterRequest;
import com.projet_agile.agile_project_manager.dto.response.AuthResponse;

public interface AuthService {

    // Crée le compte (mot de passe haché) et renvoie un token
    AuthResponse register(RegisterRequest request);

    // Vérifie email et mot de passe via AuthenticationManager et renvoie un token
    AuthResponse login(LoginRequest request);
}