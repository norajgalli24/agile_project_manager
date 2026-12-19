package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
import com.projet_agile.agile_project_manager.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toEntity(TaskRequest request) {
        Task task = new Task();
        task.setTitre(request.getTitre());
        task.setDescription(request.getDescription());
        return task;
    }

    public TaskResponse toResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitre(task.getTitre());
        response.setDescription(task.getDescription());
        response.setStatut(task.getStatut());

        if (task.getUserStory() != null) {
            response.setUserStoryId(task.getUserStory().getId());
        }

        if (task.getAssignee() != null) {
            response.setAssigneeId(task.getAssignee().getId());
            response.setAssigneeNom(task.getAssignee().getNom());
        }

        return response;
    }
}
