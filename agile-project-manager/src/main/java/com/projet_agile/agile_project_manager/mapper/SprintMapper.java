package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.model.Sprint;
import org.springframework.stereotype.Component;

@Component
public class SprintMapper {

    public Sprint toEntity(SprintRequest request) {
        Sprint sprint = new Sprint();
        sprint.setNom(request.getNom());
        sprint.setDateDebut(request.getDateDebut());
        sprint.setDateFin(request.getDateFin());
        return sprint;
    }

    public SprintResponse toResponse(Sprint sprint) {
        SprintResponse response = new SprintResponse();
        response.setId(sprint.getId());
        response.setNom(sprint.getNom());
        response.setDateDebut(sprint.getDateDebut());
        response.setDateFin(sprint.getDateFin());
        response.setStatut(sprint.getStatut());

        if (sprint.getProject() != null) {
            response.setProjectId(sprint.getProject().getId());
        }

        if (sprint.getSprintBacklog() != null) {
            response.setSprintBacklogId(sprint.getSprintBacklog().getId());
        }

        return response;
    }
}
