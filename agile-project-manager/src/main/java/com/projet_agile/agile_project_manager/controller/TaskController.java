package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import com.projet_agile.agile_project_manager.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/user-stories/{userStoryId}/tasks")
    public ResponseEntity<TaskResponse> creerTask(@PathVariable Long userStoryId,
                                                  @Valid @RequestBody TaskRequest request) {
        log.debug("POST /api/user-stories/{}/tasks", userStoryId);
        TaskResponse created = taskService.creerTask(userStoryId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/user-stories/{userStoryId}/tasks")
    public ResponseEntity<List<TaskResponse>> getTasksByUserStory(@PathVariable Long userStoryId) {
        log.debug("GET /api/user-stories/{}/tasks", userStoryId);
        return ResponseEntity.ok(taskService.getTasksByUserStory(userStoryId));
    }

    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long taskId) {
        log.debug("GET /api/tasks/{}", taskId);
        return ResponseEntity.ok(taskService.getTask(taskId));
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long taskId,
                                                   @Valid @RequestBody TaskRequest request) {
        log.debug("PUT /api/tasks/{}", taskId);
        return ResponseEntity.ok(taskService.updateTask(taskId, request));
    }

    // Exemple : PATCH /api/tasks/1/status?statut=IN_PROGRESS
    @PatchMapping("/tasks/{taskId}/status")
    public ResponseEntity<TaskResponse> changerStatutTask(@PathVariable Long taskId,
                                                          @RequestParam Statut statut) {
        log.debug("PATCH /api/tasks/{}/status?statut={}", taskId, statut);
        return ResponseEntity.ok(taskService.changerStatutTask(taskId, statut));
    }

    @PatchMapping("/tasks/{taskId}/assign/{userId}")
    public ResponseEntity<TaskResponse> affecterTask(@PathVariable Long taskId,
                                                     @PathVariable Long userId) {
        log.debug("PATCH /api/tasks/{}/assign/{}", taskId, userId);
        return ResponseEntity.ok(taskService.affecterTask(taskId, userId));
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        log.debug("DELETE /api/tasks/{}", taskId);
        taskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }
}
