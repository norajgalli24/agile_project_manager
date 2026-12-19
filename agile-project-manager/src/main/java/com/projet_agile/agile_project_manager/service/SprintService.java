package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;

import java.util.List;

// Contrat métier pour la gestion des sprints et le choix des User Stories
public interface SprintService {

    SprintResponse creerSprint(Long projectId, SprintRequest request);

    UserStoryResponse choisirUserStory(Long sprintId, Long userStoryId);

    List<UserStoryResponse> choisirUserStories(Long sprintId, List<Long> userStoryIds);

    List<SprintResponse> getSprintsByProject(Long projectId);
}
