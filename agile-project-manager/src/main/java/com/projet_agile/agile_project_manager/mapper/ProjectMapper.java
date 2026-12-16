package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.ProjectRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectResponse;
import com.projet_agile.agile_project_manager.model.Project;
import org.springframework.stereotype.Component;

// @Component permet à Spring de créer ce mapper et de l'injecter dans les services
@Component
public class ProjectMapper {

    // Transforme le DTO reçu (JSON) en entité Project pour l'enregistrer en base
    public Project toEntity(ProjectRequest request) {
        Project project = new Project();
        project.setNom(request.getNom());
        project.setDescription(request.getDescription());
        return project;
    }

    // Transforme l'entité Project (base de données) en DTO pour la réponse JSON
    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setNom(project.getNom());
        response.setDescription(project.getDescription());

        if (project.getProductBacklog() != null) {
            response.setProductBacklogId(project.getProductBacklog().getId());
        }

        return response;
    }
}
