package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour la gestion complète du cycle de vie des sprints
public interface SprintService {

    // Seul le SCRUM_MASTER du projet peut créer un sprint
    @PreAuthorize("@projectSecurity.hasRole(#projectId, 'SCRUM_MASTER')")
    SprintResponse creerSprint(Long projectId, SprintRequest request);

    // Lecture d'un sprint : tout membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId)")
    SprintResponse getSprint(Long sprintId);

    // Tous les membres du projet peuvent consulter les sprints
    @PreAuthorize("@projectSecurity.hasRole(#projectId)")
    List<SprintResponse> getSprintsByProject(Long projectId);

    // Lister les User Stories contenues dans ce sprint : tout membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId)")
    List<UserStoryResponse> getUserStoriesBySprint(Long sprintId);

    // Seul le SCRUM_MASTER peut ajouter ou retirer des stories d'un sprint
    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    UserStoryResponse choisirUserStory(Long sprintId, Long userStoryId);

    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    List<UserStoryResponse> choisirUserStories(Long sprintId, List<Long> userStoryIds);

    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    UserStoryResponse retirerUserStory(Long sprintId, Long userStoryId);

    // Seul le SCRUM_MASTER peut démarrer ou clôturer un sprint
    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    SprintResponse demarrerSprint(Long sprintId);

    @PreAuthorize("@projectSecurity.hasRoleOnSprint(#sprintId, 'SCRUM_MASTER')")
    SprintResponse cloturerSprint(Long sprintId);
}
