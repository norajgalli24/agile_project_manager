package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.LoginRequest;
import com.projet_agile.agile_project_manager.dto.request.RegisterRequest;
import com.projet_agile.agile_project_manager.dto.response.AuthResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.model.AppUser;
import com.projet_agile.agile_project_manager.repository.AppUserRepository;
import com.projet_agile.agile_project_manager.security.AppUserDetails;
import com.projet_agile.agile_project_manager.security.JwtService;
import com.projet_agile.agile_project_manager.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Cet email est déjà utilisé");
        }
        AppUser user = new AppUser();
        user.setNom(request.getNom());
        user.setEmail(request.getEmail());
        user.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));  // jamais en clair

        AppUser saved = appUserRepository.save(user);
        log.info("Utilisateur inscrit : id={}", saved.getId());
        return new AuthResponse(jwtService.generateToken(new AppUserDetails(saved)));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // authenticate() lance toute la chaîne du doc 4 ; mauvais identifiants = BadCredentialsException
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse()));

        AppUserDetails principal = (AppUserDetails) authentication.getPrincipal();
        log.info("Connexion réussie : userId={}", principal.getId());
        return new AuthResponse(jwtService.generateToken(principal));
    }
}