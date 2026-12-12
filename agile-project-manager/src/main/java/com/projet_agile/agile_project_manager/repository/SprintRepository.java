package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.Sprint;
import com.projet_agile.agile_project_manager.model.enums.StatutSprint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByProjectId(Long projectId);

    List<Sprint> findByProjectIdAndStatut(Long projectId, StatutSprint statut);
}
