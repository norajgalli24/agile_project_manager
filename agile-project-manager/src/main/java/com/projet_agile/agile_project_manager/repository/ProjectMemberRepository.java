package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    // Tous les membres d'un projet donné
    List<ProjectMember> findByProjectId(Long projectId);

    // Trouver le rôle d'un utilisateur sur un projet précis (règle R3 / R9)
    Optional<ProjectMember> findByUserIdAndProjectId(Long userId, Long projectId);
    // ProjectMemberRepository  (chemin : user.id et project.id)
    Optional<ProjectMember> findByUserIdAndProjectId(Long userId, Long projectId);
}
