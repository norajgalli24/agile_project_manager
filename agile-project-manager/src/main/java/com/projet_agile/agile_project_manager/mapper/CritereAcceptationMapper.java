package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.CritereAcceptationRequest;
import com.projet_agile.agile_project_manager.dto.response.CritereAcceptationResponse;
import com.projet_agile.agile_project_manager.model.CritereAcceptation;
import org.springframework.stereotype.Component;

@Component
public class CritereAcceptationMapper {

    public CritereAcceptation toEntity(CritereAcceptationRequest request) {
        CritereAcceptation critere = new CritereAcceptation();
        critere.setDescription(request.getDescription());
        return critere;
    }

    public CritereAcceptationResponse toResponse(CritereAcceptation critere) {
        CritereAcceptationResponse response = new CritereAcceptationResponse();
        response.setId(critere.getId());
        response.setDescription(critere.getDescription());
        response.setValide(critere.isValide());

        if (critere.getUserStory() != null) {
            response.setUserStoryId(critere.getUserStory().getId());
        }

        return response;
    }
}
