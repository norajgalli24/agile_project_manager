package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.EpicRequest;
import com.projet_agile.agile_project_manager.dto.response.EpicResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface EpicService {

    // Crée un Epic dans le Product Backlog donné : PRODUCT_OWNER du projet
    @PreAuthorize("@projectSecurity.hasRoleOnBacklog(#productBacklogId, 'PRODUCT_OWNER')")
    EpicResponse createEpic(Long productBacklogId, EpicRequest request);

    // Lecture : membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnEpic(#id)")
    EpicResponse getEpic(Long id);

    // Lecture : membre du projet
    @PreAuthorize("@projectSecurity.hasRoleOnBacklog(#productBacklogId)")
    List<EpicResponse> getEpicsByBacklog(Long productBacklogId);

    // L'Epic par défaut ne peut pas être renommé (règle R1, dans l'implémentation)
    @PreAuthorize("@projectSecurity.hasRoleOnEpic(#id, 'PRODUCT_OWNER')")
    EpicResponse updateEpic(Long id, EpicRequest request);

    // L'Epic par défaut ne peut pas être supprimé ; les stories des autres Epics
    // supprimés sont déplacées vers l'Epic par défaut
    @PreAuthorize("@projectSecurity.hasRoleOnEpic(#id, 'PRODUCT_OWNER')")
    void deleteEpic(Long id);
}