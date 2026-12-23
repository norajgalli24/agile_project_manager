package com.projet_agile.agile_project_manager.service;

import com.projet_agile.agile_project_manager.dto.request.ProjectMemberRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectMemberResponse;
import com.projet_agile.agile_project_manager.model.enums.Role;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

// Contrat métier pour gérer les membres d'un projet et leur rôle (règles R3 et R9)
public interface ProjectMemberService {

    // Seul le PRODUCT_OWNER du projet peut ajouter un membre
    @PreAuthorize("@projectSecurity.hasRole(#projectId, 'PRODUCT_OWNER')")
    ProjectMemberResponse addMember(Long projectId, ProjectMemberRequest request);

    // Tous les membres du projet peuvent consulter l'équipe
    @PreAuthorize("@projectSecurity.hasRole(#projectId)")
    List<ProjectMemberResponse> getMembers(Long projectId);

    // Seul le PRODUCT_OWNER du projet peut changer le rôle d'un membre
    @PreAuthorize("@projectSecurity.hasRole(#projectId, 'PRODUCT_OWNER')")
    ProjectMemberResponse updateRole(Long projectId, Long memberId, Role role);

    // Seul le PRODUCT_OWNER du projet peut retirer un membre
    @PreAuthorize("@projectSecurity.hasRole(#projectId, 'PRODUCT_OWNER')")
    void removeMember(Long projectId, Long memberId);
}
