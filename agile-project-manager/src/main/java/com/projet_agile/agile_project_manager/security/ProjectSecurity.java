package com.projet_agile.agile_project_manager.security;

import com.projet_agile.agile_project_manager.model.ProjectMember;
import com.projet_agile.agile_project_manager.repository.CritereAcceptationRepository;
import com.projet_agile.agile_project_manager.repository.EpicRepository;
import com.projet_agile.agile_project_manager.repository.ProductBacklogRepository;
import com.projet_agile.agile_project_manager.repository.ProjectMemberRepository;
import com.projet_agile.agile_project_manager.repository.SprintRepository;
import com.projet_agile.agile_project_manager.repository.TaskRepository;
import com.projet_agile.agile_project_manager.repository.UserStoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Optional;

// Bean nommé « projectSecurity » : utilisé dans @PreAuthorize("@projectSecurity....")
// Règle R9 : les permissions se vérifient PAR PROJET, avec le rôle de ProjectMember.
// Sans rôle indiqué : il suffit d'être membre du projet. Si la ressource n'existe pas : false (403).
@Component("projectSecurity")
@Transactional(readOnly = true)
public class ProjectSecurity {

    private final SecurityContextService securityContextService;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicRepository epicRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final CritereAcceptationRepository critereAcceptationRepository;

    public ProjectSecurity(SecurityContextService securityContextService,
            ProjectMemberRepository projectMemberRepository,
            ProductBacklogRepository productBacklogRepository,
            EpicRepository epicRepository,
            UserStoryRepository userStoryRepository,
            SprintRepository sprintRepository,
            TaskRepository taskRepository,
            CritereAcceptationRepository critereAcceptationRepository) {
        this.securityContextService = securityContextService;
        this.projectMemberRepository = projectMemberRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.epicRepository = epicRepository;
        this.userStoryRepository = userStoryRepository;
        this.sprintRepository = sprintRepository;
        this.taskRepository = taskRepository;
        this.critereAcceptationRepository = critereAcceptationRepository;
    }

    public boolean hasRole(Long projectId, String... roles) {
        return check(Optional.ofNullable(projectId), roles);
    }

    public boolean hasRoleOnBacklog(Long backlogId, String... roles) {
        return check(productBacklogRepository.findById(backlogId)
                .map(b -> b.getProject().getId()), roles);
    }

    public boolean hasRoleOnEpic(Long epicId, String... roles) {
        return check(epicRepository.findById(epicId)
                .map(e -> e.getProductBacklog().getProject().getId()), roles);
    }

    public boolean hasRoleOnStory(Long storyId, String... roles) {
        return check(userStoryRepository.findById(storyId)
                .map(s -> s.getEpic().getProductBacklog().getProject().getId()), roles);
    }

    public boolean hasRoleOnSprint(Long sprintId, String... roles) {
        return check(sprintRepository.findById(sprintId)
                .map(s -> s.getProject().getId()), roles);
    }

    public boolean hasRoleOnTask(Long taskId, String... roles) {
        return check(taskRepository.findById(taskId)
                .map(t -> t.getUserStory().getEpic().getProductBacklog().getProject().getId()), roles);
    }

    public boolean hasRoleOnCritere(Long critereId, String... roles) {
        return check(critereAcceptationRepository.findById(critereId)
                .map(c -> c.getUserStory().getEpic().getProductBacklog().getProject().getId()), roles);
    }

    private boolean check(Optional<Long> projectId, String[] roles) {
        if (projectId.isEmpty()) {
            return false;
        }
        Long userId = securityContextService.getCurrentUserId();
        Optional<ProjectMember> member = projectMemberRepository.findByUserIdAndProjectId(userId, projectId.get());
        if (member.isEmpty()) {
            return false; // pas membre du projet
        }
        if (roles.length == 0) {
            return true; // membre suffit
        }
        String role = member.get().getRole().name();
        return Arrays.asList(roles).contains(role);
    }
}
