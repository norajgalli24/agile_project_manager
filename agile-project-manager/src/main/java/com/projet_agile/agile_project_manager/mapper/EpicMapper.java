package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.EpicRequest;
import com.projet_agile.agile_project_manager.dto.response.EpicResponse;
import com.projet_agile.agile_project_manager.model.Epic;
import org.springframework.stereotype.Component;

@Component
public class EpicMapper {

    // Transforme EpicRequest en entité Epic (parDefaut reste false, productBacklog est défini dans le service)
    public Epic toEntity(EpicRequest request) {
        Epic epic = new Epic();
        epic.setTitre(request.getTitre());
        epic.setDescription(request.getDescription());
        return epic;
    }

    // Transforme l'entité Epic en EpicResponse pour le client
    public EpicResponse toResponse(Epic epic) {
        EpicResponse response = new EpicResponse();
        response.setId(epic.getId());
        response.setTitre(epic.getTitre());
        response.setDescription(epic.getDescription());
        response.setParDefaut(epic.isParDefaut());

        if (epic.getProductBacklog() != null) {
            response.setProductBacklogId(epic.getProductBacklog().getId());
        }

        return response;
    }
}
