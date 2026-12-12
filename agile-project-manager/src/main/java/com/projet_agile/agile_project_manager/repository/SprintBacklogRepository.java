package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.SprintBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {

    Optional<SprintBacklog> findBySprintId(Long sprintId);
}
