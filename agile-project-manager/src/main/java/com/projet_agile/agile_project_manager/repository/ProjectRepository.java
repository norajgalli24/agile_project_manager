package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// JpaRepository fournit déjà save, findById, findAll, deleteById...
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Projets dont l'utilisateur est membre
    // Chemin suivi par Spring : Project.members -> ProjectMember.user -> AppUser.id
    List<Project> findByMembersUserId(Long userId);
}