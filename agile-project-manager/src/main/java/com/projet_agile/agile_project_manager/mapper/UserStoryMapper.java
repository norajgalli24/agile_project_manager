package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.UserStoryRequest;
import com.projet_agile.agile_project_manager.dto.response.CritereAcceptationResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.model.CritereAcceptation;
import com.projet_agile.agile_project_manager.model.UserStory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserStoryMapper {

    private final CritereAcceptationMapper critereAcceptationMapper;

    public UserStoryMapper(CritereAcceptationMapper critereAcceptationMapper) {
        this.critereAcceptationMapper = critereAcceptationMapper;
    }

    // Transforme UserStoryRequest en entité UserStory (l'Epic et le statut TO_DO sont gérés par l'entité/le service)
    public UserStory toEntity(UserStoryRequest request) {
        UserStory story = new UserStory();
        story.setTitre(request.getTitre());
        story.setDescription(request.getDescription());
        story.setPriorite(request.getPriorite());
        story.setValeurMetier(request.getValeurMetier());
        story.setStoryPoints(request.getStoryPoints());
        story.setRang(request.getRang());

        if (request.getCriteresAcceptation() != null) {
            for (String desc : request.getCriteresAcceptation()) {
                CritereAcceptation critere = new CritereAcceptation();
                critere.setDescription(desc);
                critere.setUserStory(story);
                story.getCriteresAcceptation().add(critere);
            }
        }

        return story;
    }

    // Transforme l'entité UserStory en UserStoryResponse pour le client
    public UserStoryResponse toResponse(UserStory story) {
        UserStoryResponse response = new UserStoryResponse();
        response.setId(story.getId());
        response.setTitre(story.getTitre());
        response.setDescription(story.getDescription());
        response.setPriorite(story.getPriorite());
        response.setValeurMetier(story.getValeurMetier());
        response.setStatut(story.getStatut());
        response.setStoryPoints(story.getStoryPoints());
        response.setRang(story.getRang());

        List<CritereAcceptationResponse> criteres = new ArrayList<>();
        for (CritereAcceptation critere : story.getCriteresAcceptation()) {
            criteres.add(critereAcceptationMapper.toResponse(critere));
        }
        response.setCriteresAcceptation(criteres);

        if (story.getEpic() != null) {
            response.setEpicId(story.getEpic().getId());
            response.setEpicTitre(story.getEpic().getTitre());
        }

        if (story.getSprintBacklog() != null) {
            response.setSprintBacklogId(story.getSprintBacklog().getId());
        }

        return response;
    }
}
