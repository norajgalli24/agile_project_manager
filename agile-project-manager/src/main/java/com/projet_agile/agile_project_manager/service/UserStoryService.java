package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.UserStoryRequest;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface UserStoryService {

    // Crée une story en fin de backlog : PRODUCT_OWNER du projet
    @PreAuthorize("@projectSecurity.hasRoleOnBacklog(#productBacklogId, 'PRODUCT_OWNER')")
    UserStoryResponse createUserStory(Long productBacklogId, UserStoryRequest request);

    // Lecture : membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#id)")
    UserStoryResponse getUserStory(Long id);

    // Stories d'un backlog triées par rang. Filtres facultatifs (null = pas de filtre)
    @PreAuthorize("@projectSecurity.hasRoleOnBacklog(#productBacklogId)")
    List<UserStoryResponse> getUserStories(Long productBacklogId, Statut statut,
                                           Priorite priorite, Long epicId);

    // Modifie une story (et la change d'Epic si epicId est renseigné)
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#id, 'PRODUCT_OWNER')")
    UserStoryResponse updateUserStory(Long id, UserStoryRequest request);

    // Le PRODUCT_OWNER et les DEVELOPER peuvent changer le statut (hypothèse 3 du document)
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#id, 'PRODUCT_OWNER', 'DEVELOPER')")
    UserStoryResponse changeStatus(Long id, Statut statut);

    // « Prioriser » : place la story au rang demandé et décale les autres
    @PreAuthorize("@projectSecurity.hasRoleOnStory(#id, 'PRODUCT_OWNER')")
    UserStoryResponse changeRang(Long id, int nouveauRang);

    @PreAuthorize("@projectSecurity.hasRoleOnStory(#id, 'PRODUCT_OWNER')")
    void deleteUserStory(Long id);
}