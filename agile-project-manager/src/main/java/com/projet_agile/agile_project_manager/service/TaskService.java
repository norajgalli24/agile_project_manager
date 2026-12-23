package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour la gestion complète des tâches
public interface TaskService {

    // Seul un DEVELOPER du projet peut créer une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId, 'DEVELOPER')")
    TaskResponse creerTask(Long userStoryId, TaskRequest request);

    // Lecture d'une tâche : tout membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId)")
    TaskResponse getTask(Long taskId);

    // Tous les membres du projet peuvent consulter les tâches d'une story
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId)")
    List<TaskResponse> getTasksByUserStory(Long userStoryId);

    // Seul un DEVELOPER peut modifier une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId, 'DEVELOPER')")
    TaskResponse updateTask(Long taskId, TaskRequest request);

    // Seul un DEVELOPER peut faire avancer le statut d'une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId, 'DEVELOPER')")
    TaskResponse changerStatutTask(Long taskId, Statut statut);

    // Le SCRUM_MASTER ou un DEVELOPER du projet peut affecter une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId, 'SCRUM_MASTER', 'DEVELOPER')")
    TaskResponse affecterTask(Long taskId, Long userId);

    // Seul un DEVELOPER peut supprimer une tâche
    @PreAuthorize("@projectSecurity.hasRoleOnTask(#taskId, 'DEVELOPER')")
    void deleteTask(Long taskId);
}
