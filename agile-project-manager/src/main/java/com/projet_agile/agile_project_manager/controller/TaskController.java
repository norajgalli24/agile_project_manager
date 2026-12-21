package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.TaskRequest;
import com.projet_agile.agile_project_manager.dto.response.TaskResponse;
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

    @PatchMapping("/tasks/{taskId}/assign/{userId}")
    public ResponseEntity<TaskResponse> affecterTask(@PathVariable Long taskId,
                                                     @PathVariable Long userId) {
        log.debug("PATCH /api/tasks/{}/assign/{}", taskId, userId);
        return ResponseEntity.ok(taskService.affecterTask(taskId, userId));
    }
}
