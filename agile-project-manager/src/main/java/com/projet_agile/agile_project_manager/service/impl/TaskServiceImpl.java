package com.projet_agile.agile_project_manager.service.impl;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
import com.projet_agile.agile_project_manager.exception.BusinessRuleException;
import com.projet_agile.agile_project_manager.exception.ResourceNotFoundException;
import com.projet_agile.agile_project_manager.mapper.TaskMapper;
import com.projet_agile.agile_project_manager.model.AppUser;
import com.projet_agile.agile_project_manager.model.Task;
import com.projet_agile.agile_project_manager.model.UserStory;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import com.projet_agile.agile_project_manager.model.enums.StatutSprint;
import com.projet_agile.agile_project_manager.repository.AppUserRepository;
import com.projet_agile.agile_project_manager.repository.ProjectMemberRepository;
import com.projet_agile.agile_project_manager.repository.TaskRepository;
import com.projet_agile.agile_project_manager.repository.UserStoryRepository;
import com.projet_agile.agile_project_manager.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final AppUserRepository appUserRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskMapper taskMapper;

    public TaskServiceImpl(TaskRepository taskRepository,
                           UserStoryRepository userStoryRepository,
                           AppUserRepository appUserRepository,
                           ProjectMemberRepository projectMemberRepository,
                           TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userStoryRepository = userStoryRepository;
        this.appUserRepository = appUserRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskResponse creerTask(Long userStoryId, TaskRequest request) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new ResourceNotFoundException("User Story introuvable avec l'id : " + userStoryId));

        // Règle R2 : une Task ne peut exister que si sa User Story est dans un SprintBacklog
        if (story.getSprintBacklog() == null) {
            throw new BusinessRuleException("Impossible de créer une tâche : la User Story doit d'abord être dans un sprint");
        }

        // Règle R7 : pas de nouvelle tâche dans un sprint déjà terminé
        if (story.getSprintBacklog().getSprint().getStatut() == StatutSprint.TERMINE) {
            throw new BusinessRuleException("Impossible de créer une tâche dans un sprint terminé");
        }

        Task task = taskMapper.toEntity(request);
        task.setUserStory(story);

        if (request.getAssigneeId() != null) {
            assignerMembre(task, request.getAssigneeId());
        }

        Task savedTask = taskRepository.save(task);
        log.info("Tâche créée id={} pour la User Story id={}", savedTask.getId(), userStoryId);

        return taskMapper.toResponse(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId) {
        return taskMapper.toResponse(findTask(taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new ResourceNotFoundException("User Story introuvable avec l'id : " + userStoryId);
        }

        List<Task> tasks = taskRepository.findByUserStoryId(userStoryId);
        List<TaskResponse> responses = new ArrayList<>();
        for (Task task : tasks) {
            responses.add(taskMapper.toResponse(task));
        }
        return responses;
    }

    @Override
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        Task task = findTaskModifiable(taskId);

        task.setTitre(request.getTitre());
        task.setDescription(request.getDescription());

        if (request.getAssigneeId() != null) {
            assignerMembre(task, request.getAssigneeId());
        }

        log.info("Tâche modifiée : id={}", taskId);
        return taskMapper.toResponse(task);
    }

    @Override
    public TaskResponse changerStatutTask(Long taskId, Statut statut) {
        if (statut == null) {
            throw new BusinessRuleException("Le statut est obligatoire");
        }
        Task task = findTaskModifiable(taskId);
        Statut ancien = task.getStatut();
        task.setStatut(statut);

        log.info("Statut de la tâche id={} : {} -> {}", taskId, ancien, statut);
        return taskMapper.toResponse(task);
    }

    @Override
    public TaskResponse affecterTask(Long taskId, Long userId) {
        Task task = findTaskModifiable(taskId);

        assignerMembre(task, userId);

        log.info("Tâche id={} affectée à l'utilisateur id={}", taskId, userId);
        return taskMapper.toResponse(task);
    }

    @Override
    public void deleteTask(Long taskId) {
        Task task = findTaskModifiable(taskId);
        taskRepository.delete(task);
        log.info("Tâche supprimée : id={}", taskId);
    }

    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche introuvable avec l'id : " + taskId));
    }

    private Task findTaskModifiable(Long taskId) {
        Task task = findTask(taskId);
        if (task.getUserStory().getSprintBacklog() != null
                && task.getUserStory().getSprintBacklog().getSprint().getStatut() == StatutSprint.TERMINE) {
            throw new BusinessRuleException("Impossible de modifier une tâche d'un sprint terminé");
        }
        return task;
    }

    // Méthode interne partagée : vérifie que l'utilisateur existe et qu'il est membre du projet
    private void assignerMembre(Task task, Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'id : " + userId));

        Long projectId = task.getUserStory().getEpic().getProductBacklog().getProject().getId();
        boolean estMembre = projectMemberRepository.findByUserIdAndProjectId(userId, projectId).isPresent();

        if (!estMembre) {
            throw new BusinessRuleException("L'utilisateur id=" + userId + " n'est pas membre de ce projet");
        }

        task.setAssignee(user);
    }
}
