package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.CritereAcceptationRequest;
import com.projet_agile.agile_project_manager.dto.response.CritereAcceptationResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour gérer les critères d'acceptation d'une User Story
public interface CritereAcceptationService {

    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId, 'PRODUCT_OWNER')")
    CritereAcceptationResponse createCritere(Long userStoryId, CritereAcceptationRequest request);

    @PreAuthorize("@projectSecurity.hasRoleOnStory(#userStoryId)")
    List<CritereAcceptationResponse> getCriteresByUserStory(Long userStoryId);

    @PreAuthorize("@projectSecurity.hasRoleOnCritere(#critereId, 'PRODUCT_OWNER')")
    CritereAcceptationResponse updateCritere(Long critereId, CritereAcceptationRequest request);

    // Le PRODUCT_OWNER ou un DEVELOPER peut marquer un critère comme validé/non validé
    @PreAuthorize("@projectSecurity.hasRoleOnCritere(#critereId, 'PRODUCT_OWNER', 'DEVELOPER')")
    CritereAcceptationResponse validerCritere(Long critereId, boolean valide);

    @PreAuthorize("@projectSecurity.hasRoleOnCritere(#critereId, 'PRODUCT_OWNER')")
    void deleteCritere(Long critereId);
}
