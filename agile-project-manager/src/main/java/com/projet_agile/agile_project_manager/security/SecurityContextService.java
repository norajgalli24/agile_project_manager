package com.projet_agile.agile_project_manager.security;

import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.model.AppUser;
import com.projet_agile.agile_project_manager.repository.AppUserRepository;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Seul endroit du projet qui lit le SecurityContext : « qui est connecté ? »
@Component
public class SecurityContextService {
    // c'est la classe de contexte
    private final AppUserRepository appUserRepository;

    public SecurityContextService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUserDetails getCurrentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUserDetails principal)) {
            throw new AuthenticationCredentialsNotFoundException("Aucun utilisateur authentifié");
        }
        return principal;
    }

    public Long getCurrentUserId() {
        return getCurrentPrincipal().getId();
    }

    public AppUser getCurrentUser() {
        Long id = getCurrentUserId();
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : id=" + id));
    }
}
