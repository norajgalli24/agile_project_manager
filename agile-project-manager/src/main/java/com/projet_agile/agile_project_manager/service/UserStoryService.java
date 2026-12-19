package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.UserStoryRequest;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;

import java.util.List;

public interface UserStoryService {

    // Crée une story en fin de backlog (dans l'Epic donné, sinon l'Epic par défaut)
    UserStoryResponse createUserStory(Long productBacklogId, UserStoryRequest request);

    UserStoryResponse getUserStory(Long id);

    // Stories d'un backlog, triées par rang. Les trois filtres sont facultatifs (null = pas de filtre)
    List<UserStoryResponse> getUserStories(Long productBacklogId, Statut statut,
                                           Priorite priorite, Long epicId);

    // Modifie une story (et la change d'Epic si epicId est renseigné)
    UserStoryResponse updateUserStory(Long id, UserStoryRequest request);

    UserStoryResponse changeStatus(Long id, Statut statut);

    // « Prioriser » : place la story au rang demandé et décale les autres
    UserStoryResponse changeRang(Long id, int nouveauRang);

    void deleteUserStory(Long id);
}