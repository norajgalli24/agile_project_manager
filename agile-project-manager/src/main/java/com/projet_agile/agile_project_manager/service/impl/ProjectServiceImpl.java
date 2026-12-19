package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.ProjectRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectResponse;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.ProjectMapper;
import com.projet_agile.agile_project_manager.model.Epic;
import com.projet_agile.agile_project_manager.model.ProductBacklog;
import com.projet_agile.agile_project_manager.model.Project;
import com.projet_agile.agile_project_manager.model.ProjectMember;
import com.projet_agile.agile_project_manager.model.enums.Role;
import com.projet_agile.agile_project_manager.repository.ProjectRepository;
import com.projet_agile.agile_project_manager.security.SecurityContextService;
import com.projet_agile.agile_project_manager.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    // Nom de l'Epic par défaut : un choix de notre part (le cahier ne l'impose pas)
    private static final String TITRE_EPIC_PAR_DEFAUT = "Sans epic";

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final SecurityContextService securityContextService;

    // Spring injecte le repository, le mapper et le service de contexte (tous sont des beans)
    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectMapper projectMapper,
                              SecurityContextService securityContextService) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
        this.securityContextService = securityContextService;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        // 1. Le mapper convertit le DTO en entité (nom et description)
        Project project = projectMapper.toEntity(request);

        // 2. Son Product Backlog (composition : un projet a toujours un backlog)
        ProductBacklog backlog = new ProductBacklog();
        backlog.setNom("Backlog de " + project.getNom());
        backlog.setProject(project);
        project.setProductBacklog(backlog);

        // 3. L'Epic par défaut (règle R1) : c'est une règle métier, donc dans le service
        Epic epicParDefaut = new Epic();
        epicParDefaut.setTitre(TITRE_EPIC_PAR_DEFAUT);
        epicParDefaut.setParDefaut(true);
        epicParDefaut.setProductBacklog(backlog);
        backlog.getEpics().add(epicParDefaut);

        // 4. Le créateur devient PRODUCT_OWNER du projet (hypothèse à valider avec le prof)
        ProjectMember createur = new ProjectMember();
        createur.setUser(securityContextService.getCurrentUser());
        createur.setProject(project);
        createur.setRole(Role.PRODUCT_OWNER);
        project.getMembers().add(createur);

        // 5. Un seul save : le cascade ALL enregistre backlog, Epic et membre avec le projet
        Project saved = projectRepository.save(project);

        log.info("Projet créé : id={}, nom={}", saved.getId(), saved.getNom());
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long id) {
        return projectMapper.toResponse(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        // Seulement les projets dont l'utilisateur connecté est membre
        return projectRepository.findByMembersUserId(securityContextService.getCurrentUserId()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        Project project = findProject(id);
        project.setNom(request.getNom());
        project.setDescription(request.getDescription());
        // Pas de save() : dans une transaction, Hibernate enregistre la modification
        // tout seul au commit (« dirty checking »).

        log.info("Projet modifié : id={}", id);
        return projectMapper.toResponse(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : id=" + id));
    }
}