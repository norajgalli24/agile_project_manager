package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;

import java.util.List;

// Contrat métier pour la gestion et l'affectation des tâches
public interface TaskService {

    TaskResponse creerTask(Long userStoryId, TaskRequest request);

    TaskResponse affecterTask(Long taskId, Long userId);

    List<TaskResponse> getTasksByUserStory(Long userStoryId);
}
