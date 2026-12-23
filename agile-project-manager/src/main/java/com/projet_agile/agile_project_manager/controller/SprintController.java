package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.SprintRequest;
import com.projet_agile.agile_project_manager.dto.response.SprintResponse;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.service.SprintService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SprintController {

    private static final Logger log = LoggerFactory.getLogger(SprintController.class);

    private final SprintService sprintService;

    public SprintController(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @PostMapping("/projects/{projectId}/sprints")
    public ResponseEntity<SprintResponse> creerSprint(@PathVariable Long projectId,
                                                      @Valid @RequestBody SprintRequest request) {
        log.debug("POST /api/projects/{}/sprints", projectId);
        SprintResponse created = sprintService.creerSprint(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/projects/{projectId}/sprints")
    public ResponseEntity<List<SprintResponse>> getSprintsByProject(@PathVariable Long projectId) {
        log.debug("GET /api/projects/{}/sprints", projectId);
        return ResponseEntity.ok(sprintService.getSprintsByProject(projectId));
    }

    @GetMapping("/sprints/{sprintId}")
    public ResponseEntity<SprintResponse> getSprint(@PathVariable Long sprintId) {
        log.debug("GET /api/sprints/{}", sprintId);
        return ResponseEntity.ok(sprintService.getSprint(sprintId));
    }

    @GetMapping("/sprints/{sprintId}/user-stories")
    public ResponseEntity<List<UserStoryResponse>> getUserStoriesBySprint(@PathVariable Long sprintId) {
        log.debug("GET /api/sprints/{}/user-stories", sprintId);
        return ResponseEntity.ok(sprintService.getUserStoriesBySprint(sprintId));
    }

    @PostMapping("/sprints/{sprintId}/user-stories/{userStoryId}")
    public ResponseEntity<UserStoryResponse> choisirUserStory(@PathVariable Long sprintId,
                                                              @PathVariable Long userStoryId) {
        log.debug("POST /api/sprints/{}/user-stories/{}", sprintId, userStoryId);
        return ResponseEntity.ok(sprintService.choisirUserStory(sprintId, userStoryId));
    }

    @PostMapping("/sprints/{sprintId}/user-stories")
    public ResponseEntity<List<UserStoryResponse>> choisirUserStories(@PathVariable Long sprintId,
                                                                      @RequestBody List<Long> userStoryIds) {
        log.debug("POST /api/sprints/{}/user-stories", sprintId);
        return ResponseEntity.ok(sprintService.choisirUserStories(sprintId, userStoryIds));
    }

    @DeleteMapping("/sprints/{sprintId}/user-stories/{userStoryId}")
    public ResponseEntity<UserStoryResponse> retirerUserStory(@PathVariable Long sprintId,
                                                              @PathVariable Long userStoryId) {
        log.debug("DELETE /api/sprints/{}/user-stories/{}", sprintId, userStoryId);
        return ResponseEntity.ok(sprintService.retirerUserStory(sprintId, userStoryId));
    }

    @PatchMapping("/sprints/{sprintId}/start")
    public ResponseEntity<SprintResponse> demarrerSprint(@PathVariable Long sprintId) {
        log.debug("PATCH /api/sprints/{}/start", sprintId);
        return ResponseEntity.ok(sprintService.demarrerSprint(sprintId));
    }

    @PatchMapping("/sprints/{sprintId}/close")
    public ResponseEntity<SprintResponse> cloturerSprint(@PathVariable Long sprintId) {
        log.debug("PATCH /api/sprints/{}/close", sprintId);
        return ResponseEntity.ok(sprintService.cloturerSprint(sprintId));
    }
}
