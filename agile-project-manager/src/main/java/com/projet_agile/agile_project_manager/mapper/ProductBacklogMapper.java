package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.response.ProductBacklogResponse;
import com.projet_agile.agile_project_manager.model.ProductBacklog;
import org.springframework.stereotype.Component;

@Component
public class ProductBacklogMapper {

    // Transforme l'entité ProductBacklog en DTO de réponse
    public ProductBacklogResponse toResponse(ProductBacklog backlog) {
        ProductBacklogResponse response = new ProductBacklogResponse();
        response.setId(backlog.getId());
        response.setNom(backlog.getNom());

        if (backlog.getProject() != null) {
            response.setProjectId(backlog.getProject().getId());
        }

        return response;
    }
}
