package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.SprintMapper;
import com.projet_agile.agile_project_manager.mapper.UserStoryMapper;
import com.projet_agile.agile_project_manager.model.Project;
import com.projet_agile.agile_project_manager.model.Sprint;
import com.projet_agile.agile_project_manager.model.SprintBacklog;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.model.enums.StatutSprint;
import com.projet_agile.agile_project_manager.repository.ProjectRepository;
import com.projet_agile.agile_project_manager.repository.SprintRepository;
import com.projet_agile.agile_project_manager.repository.UserStoryRepository;
import com.projet_agile.agile_project_manager.service.SprintService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SprintServiceImpl implements SprintService {

    private static final Logger log = LoggerFactory.getLogger(SprintServiceImpl.class);

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintMapper sprintMapper;
    private final UserStoryMapper userStoryMapper;

    public SprintServiceImpl(SprintRepository sprintRepository,
                             ProjectRepository projectRepository,
                             UserStoryRepository userStoryRepository,
                             SprintMapper sprintMapper,
                             UserStoryMapper userStoryMapper) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
        this.sprintMapper = sprintMapper;
        this.userStoryMapper = userStoryMapper;
    }

    @Override
    public SprintResponse creerSprint(Long projectId, SprintRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable avec l'id : " + projectId));

        if (!request.getDateFin().isAfter(request.getDateDebut())) {
            throw new BusinessRuleException("La date de fin doit être postérieure à la date de début");
        }

        Sprint sprint = sprintMapper.toEntity(request);
        sprint.setProject(project);
        sprint.setStatut(StatutSprint.PLANIFIE);

        // Règle R5 : chaque Sprint possède exactement un SprintBacklog
        SprintBacklog sprintBacklog = new SprintBacklog();
        sprintBacklog.setNom("Sprint Backlog - " + sprint.getNom());
        sprintBacklog.setSprint(sprint);
        sprint.setSprintBacklog(sprintBacklog);

        Sprint savedSprint = sprintRepository.save(sprint);
        log.info("Sprint créé id={} pour le projet id={}", savedSprint.getId(), projectId);

        return sprintMapper.toResponse(savedSprint);
    }

    @Override
    public UserStoryResponse choisirUserStory(Long sprintId, Long userStoryId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint introuvable avec l'id : " + sprintId));

        if (sprint.getStatut() == StatutSprint.TERMINE) {
            throw new BusinessRuleException("Impossible d'ajouter une story à un sprint terminé");
        }

        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable avec l'id : " + userStoryId));

        // Règle R4 : la story doit appartenir au même projet que le sprint
        Long storyProjectId = story.getEpic().getProductBacklog().getProject().getId();
        if (!storyProjectId.equals(sprint.getProject().getId())) {
            throw new BusinessRuleException("Cette User Story n'appartient pas au même projet que le sprint");
        }

        if (story.getSprintBacklog() != null) {
            throw new BusinessRuleException("Cette User Story appartient déjà à un sprint");
        }

        story.setSprintBacklog(sprint.getSprintBacklog());
        UserStory savedStory = userStoryRepository.save(story);
        log.info("User Story id={} ajoutée au sprint id={}", userStoryId, sprintId);

        return userStoryMapper.toResponse(savedStory);
    }

    @Override
    public List<UserStoryResponse> choisirUserStories(Long sprintId, List<Long> userStoryIds) {
        List<UserStoryResponse> result = new ArrayList<>();
        for (Long storyId : userStoryIds) {
            result.add(choisirUserStory(sprintId, storyId));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintResponse> getSprintsByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Projet introuvable avec l'id : " + projectId);
        }

        List<Sprint> sprints = sprintRepository.findByProjectId(projectId);
        List<SprintResponse> responses = new ArrayList<>();
        for (Sprint sprint : sprints) {
            responses.add(sprintMapper.toResponse(sprint));
        }
        return responses;
    }
}
