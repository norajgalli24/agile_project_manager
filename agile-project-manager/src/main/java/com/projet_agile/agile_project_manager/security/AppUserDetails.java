package com.projet_agile.agile_project_manager.security;

import com.projet_agile.agile_project_manager.model.AppUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserDetails implements UserDetails {
    // cette classe adapte notre AppUser à ce que Spring Security comprend. private
    // final Long id;
    private final Long id;
    private final String email;
    private final String motDePasse;

    public AppUserDetails(AppUser user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.motDePasse = user.getMotDePasse();
    }

    public Long getId() {
        return id;
    }

    // Pas de rôle global : les rôles sont par projet (ProjectMember)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }

    // L'identifiant de connexion est l'email
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}