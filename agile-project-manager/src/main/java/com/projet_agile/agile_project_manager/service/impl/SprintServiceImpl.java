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
import com.projet_agile.agile_project_manager.model.Task;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.model.enums.Statut;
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
    @Transactional(readOnly = true)
    public SprintResponse getSprint(Long sprintId) {
        return sprintMapper.toResponse(findSprint(sprintId));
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

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponse> getUserStoriesBySprint(Long sprintId) {
        Sprint sprint = findSprint(sprintId);
        List<UserStory> stories = userStoryRepository.findBySprintBacklogId(sprint.getSprintBacklog().getId());

        List<UserStoryResponse> responses = new ArrayList<>();
        for (UserStory story : stories) {
            responses.add(userStoryMapper.toResponse(story));
        }
        return responses;
    }

    @Override
    public UserStoryResponse choisirUserStory(Long sprintId, Long userStoryId) {
        Sprint sprint = findSprint(sprintId);

        if (sprint.getStatut() == StatutSprint.TERMINE) {
            throw new BusinessRuleException("Impossible d'ajouter une story à un sprint terminé");
        }

        UserStory story = findStory(userStoryId);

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
    public UserStoryResponse retirerUserStory(Long sprintId, Long userStoryId) {
        Sprint sprint = findSprint(sprintId);

        if (sprint.getStatut() == StatutSprint.TERMINE) {
            throw new BusinessRuleException("Impossible de modifier un sprint déjà terminé");
        }

        UserStory story = findStory(userStoryId);

        if (story.getSprintBacklog() == null
                || !story.getSprintBacklog().getId().equals(sprint.getSprintBacklog().getId())) {
            throw new BusinessRuleException("Cette User Story n'appartient pas au sprint id=" + sprintId);
        }

        // Règle R6 (à confirmer avec le professeur) : refus si une tâche n'est plus TO_DO, sinon suppression des tâches
        for (Task task : story.getTasks()) {
            if (task.getStatut() != Statut.TO_DO) {
                throw new BusinessRuleException(
                        "Impossible de retirer la story : au moins une tâche n'est plus à l'état TO_DO");
            }
        }
        story.getTasks().clear();
        story.setSprintBacklog(null);

        log.info("User Story id={} retirée du sprint id={}", userStoryId, sprintId);
        return userStoryMapper.toResponse(story);
    }

    @Override
    public SprintResponse demarrerSprint(Long sprintId) {
        Sprint sprint = findSprint(sprintId);

        if (sprint.getStatut() != StatutSprint.PLANIFIE) {
            throw new BusinessRuleException("Seul un sprint PLANIFIE peut être démarré");
        }

        // Un seul sprint actif (EN_COURS) à la fois sur un même projet
        List<Sprint> sprintsEnCours = sprintRepository.findByProjectIdAndStatut(
                sprint.getProject().getId(), StatutSprint.EN_COURS);
        if (!sprintsEnCours.isEmpty()) {
            throw new BusinessRuleException("Un autre sprint est déjà en cours sur ce projet");
        }

        sprint.setStatut(StatutSprint.EN_COURS);
        log.info("Sprint démarré : id={}", sprintId);
        return sprintMapper.toResponse(sprint);
    }

    @Override
    public SprintResponse cloturerSprint(Long sprintId) {
        Sprint sprint = findSprint(sprintId);

        if (sprint.getStatut() != StatutSprint.EN_COURS) {
            throw new BusinessRuleException("Seul un sprint EN_COURS peut être clôturé");
        }

        sprint.setStatut(StatutSprint.TERMINE);

        // Règle R8 (à confirmer avec l'encadrant) : les stories non terminées retournent au Product Backlog
        List<UserStory> stories = userStoryRepository.findBySprintBacklogId(sprint.getSprintBacklog().getId());
        int storiesRetournees = 0;
        for (UserStory story : stories) {
            if (story.getStatut() != Statut.DONE) {
                story.setSprintBacklog(null);
                storiesRetournees++;
            }
        }

        log.info("Sprint clôturé : id={}, {} story(s) non terminée(s) retournée(s) au backlog",
                sprintId, storiesRetournees);
        return sprintMapper.toResponse(sprint);
    }

    private Sprint findSprint(Long sprintId) {
        return sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint introuvable avec l'id : " + sprintId));
    }

    private UserStory findStory(Long userStoryId) {
        return userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable avec l'id : " + userStoryId));
    }
}
