package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour la gestion et l'affectation des tâches
public interface TaskService {

    // Seul un DEVELOPER du projet peut créer une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId, 'DEVELOPER')")
    TaskResponse creerTask(Long userStoryId, TaskRequest request);

    // Le SCRUM_MASTER ou un DEVELOPER du projet peut affecter une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId, 'SCRUM_MASTER', 'DEVELOPER')")
    TaskResponse affecterTask(Long taskId, Long userId);

    // Tous les membres du projet peuvent consulter les tâches d'une story
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId)")
    List<TaskResponse> getTasksByUserStory(Long userStoryId);
}
