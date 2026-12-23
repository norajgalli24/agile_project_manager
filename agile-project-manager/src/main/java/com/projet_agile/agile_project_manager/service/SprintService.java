package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour la gestion des sprints et le choix des User Stories
public interface SprintService {

    // Seul le SCRUM_MASTER du projet peut créer un sprint
    @PreAuthorize("@projectSecurity.hasRole(#projectId, 'SCRUM_MASTER')")
    SprintResponse creerSprint(Long projectId, SprintRequest request);

    // Seul le SCRUM_MASTER du projet peut ajouter une story au sprint
    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    UserStoryResponse choisirUserStory(Long sprintId, Long userStoryId);

    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    List<UserStoryResponse> choisirUserStories(Long sprintId, List<Long> userStoryIds);

    // Tous les membres du projet peuvent consulter les sprints
    @PreAuthorize("@projectSecurity.hasRole(#projectId)")
    List<SprintResponse> getSprintsByProject(Long projectId);
}
