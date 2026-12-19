package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.ProjectRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface ProjectService {

    // Tout utilisateur connecté peut créer un projet (il en devient PRODUCT_OWNER)
    @PreAuthorize("isAuthenticated()")
    ProjectResponse createProject(ProjectRequest request);

    // Il faut être membre du projet
    @PreAuthorize("@projectSecurity.hasRole(#id)")
    ProjectResponse getProject(Long id);

    // Connecté suffit : l'implémentation ne renvoie que les projets de l'utilisateur
    @PreAuthorize("isAuthenticated()")
    List<ProjectResponse> getAllProjects();

    // Seul le PRODUCT_OWNER du projet peut le modifier
    @PreAuthorize("@projectSecurity.hasRole(#id, 'PRODUCT_OWNER')")
    ProjectResponse updateProject(Long id, ProjectRequest request);
}