package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {

    // Récupère le ProductBacklog d'un projet
    Optional<ProductBacklog> findByProjectId(Long projectId);
}
