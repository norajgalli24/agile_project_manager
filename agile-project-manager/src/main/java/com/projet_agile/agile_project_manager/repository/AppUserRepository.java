package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // Utile pour la connexion (login) et la recherche par email
    Optional<AppUser> findByEmail(String email);

    // Vérifie rapidement si un email est déjà utilisé à l'inscription
    boolean existsByEmail(String email);
    // AppUserRepository
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
