package com.projet_agile.agile_project_manager.repository;

import com.projet_agile.agile_project_manager.model.Task;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserStoryId(Long userStoryId);

    List<Task> findByAssigneeId(Long assigneeId);

    List<Task> findByStatut(Statut statut);
}
