package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.ProjectMemberRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectMemberResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.ProjectMemberMapper;
import com.projet_agile.agile_project_manager.model.AppUser;
import com.projet_agile.agile_project_manager.model.Project;
import com.projet_agile.agile_project_manager.model.ProjectMember;
import com.projet_agile.agile_project_manager.model.enums.Role;
import com.projet_agile.agile_project_manager.repository.AppUserRepository;
import com.projet_agile.agile_project_manager.repository.ProjectMemberRepository;
import com.projet_agile.agile_project_manager.repository.ProjectRepository;
import com.projet_agile.agile_project_manager.security.SecurityContextService;
import com.projet_agile.agile_project_manager.service.ProjectMemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private static final Logger log = LoggerFactory.getLogger(ProjectMemberServiceImpl.class);

    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectRepository projectRepository;
    private final AppUserRepository appUserRepository;
    private final ProjectMemberMapper projectMemberMapper;
    private final SecurityContextService securityContextService;

    public ProjectMemberServiceImpl(ProjectMemberRepository projectMemberRepository,
                                    ProjectRepository projectRepository,
                                    AppUserRepository appUserRepository,
                                    ProjectMemberMapper projectMemberMapper,
                                    SecurityContextService securityContextService) {
        this.projectMemberRepository = projectMemberRepository;
        this.projectRepository = projectRepository;
        this.appUserRepository = appUserRepository;
        this.projectMemberMapper = projectMemberMapper;
        this.securityContextService = securityContextService;
    }

    @Override
    public ProjectMemberResponse addMember(Long projectId, ProjectMemberRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : id=" + projectId));

        AppUser user = appUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : email=" + request.getEmail()));

        // Règle R3 : un utilisateur ne peut avoir qu'un seul rôle sur un même projet
        if (projectMemberRepository.findByUserIdAndProjectId(user.getId(), projectId).isPresent()) {
            throw new BusinessRuleException("Cet utilisateur est déjà membre du projet");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(request.getRole());

        ProjectMember saved = projectMemberRepository.save(member);
        log.info("Membre ajouté : userId={}, projectId={}, role={}", user.getId(), projectId, request.getRole());
        return projectMemberMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getMembers(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Projet introuvable : id=" + projectId);
        }

        List<ProjectMember> members = projectMemberRepository.findByProjectId(projectId);
        List<ProjectMemberResponse> responses = new ArrayList<>();
        for (ProjectMember member : members) {
            responses.add(projectMemberMapper.toResponse(member));
        }
        return responses;
    }

    @Override
    public ProjectMemberResponse updateRole(Long projectId, Long memberId, Role role) {
        if (role == null) {
            throw new BusinessRuleException("Le rôle est obligatoire");
        }
        ProjectMember member = findMemberInProject(projectId, memberId);

        if (member.getUser().getId().equals(securityContextService.getCurrentUserId())
                && role != Role.PRODUCT_OWNER) {
            throw new BusinessRuleException("Vous ne pouvez pas retirer votre propre rôle de PRODUCT_OWNER");
        }

        member.setRole(role);
        log.info("Rôle modifié : memberId={}, projectId={}, nouveauRole={}", memberId, projectId, role);
        return projectMemberMapper.toResponse(member);
    }

    @Override
    public void removeMember(Long projectId, Long memberId) {
        ProjectMember member = findMemberInProject(projectId, memberId);

        if (member.getUser().getId().equals(securityContextService.getCurrentUserId())) {
            throw new BusinessRuleException("Le PRODUCT_OWNER ne peut pas se retirer lui-même du projet");
        }

        projectMemberRepository.delete(member);
        log.info("Membre retiré : memberId={}, projectId={}", memberId, projectId);
    }

    private ProjectMember findMemberInProject(Long projectId, Long memberId) {
        ProjectMember member = projectMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Membre introuvable : id=" + memberId));

        if (!member.getProject().getId().equals(projectId)) {
            throw new BusinessRuleException("Ce membre n'appartient pas au projet id=" + projectId);
        }
        return member;
    }
}
