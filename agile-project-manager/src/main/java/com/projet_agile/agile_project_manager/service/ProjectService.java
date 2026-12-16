package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.ProjectRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectResponse;

import java.util.List;

public interface ProjectService {

    // Crée le projet, son Product Backlog et son Epic par défaut (règle R1)
    ProjectResponse createProject(ProjectRequest request);

    // Renvoie un projet, ou lève ResourceNotFoundException s'il n'existe pas
    ProjectResponse getProject(Long id);

    // Renvoie tous les projets
    List<ProjectResponse> getAllProjects();

    // Modifie le nom et la description d'un projet
    ProjectResponse updateProject(Long id, ProjectRequest request);
}