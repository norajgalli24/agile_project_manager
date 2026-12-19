package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository fournit déjà save, findById, findAll, deleteById...
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // ProjectRepository  (chemin : members.user.id)
    List<Project> findByMembersUserId(Long userId);
}
