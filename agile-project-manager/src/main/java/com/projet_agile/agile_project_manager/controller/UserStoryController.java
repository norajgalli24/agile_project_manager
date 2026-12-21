package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.UserStoryRequest;
import com.projet_agile.agile_project_manager.dto.response.UserStoryResponse;
import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;
import com.projet_agile.agile_project_manager.service.UserStoryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserStoryController {

    private static final Logger log = LoggerFactory.getLogger(UserStoryController.class);

    private final UserStoryService userStoryService;

    public UserStoryController(UserStoryService userStoryService) {
        this.userStoryService = userStoryService;
    }

    @PostMapping("/product-backlogs/{productBacklogId}/user-stories")
    public ResponseEntity<UserStoryResponse> createUserStory(@PathVariable Long productBacklogId,
                                                             @Valid @RequestBody UserStoryRequest request) {
        log.debug("POST /api/product-backlogs/{}/user-stories", productBacklogId);
        UserStoryResponse created = userStoryService.createUserStory(productBacklogId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Exemple d'appel avec filtres optionnels : /api/product-backlogs/1/user-stories?statut=TO_DO&priorite=MUST
    @GetMapping("/product-backlogs/{productBacklogId}/user-stories")
    public ResponseEntity<List<UserStoryResponse>> getUserStories(
            @PathVariable Long productBacklogId,
            @RequestParam(required = false) Statut statut,
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) Long epicId) {
        log.debug("GET /api/product-backlogs/{}/user-stories", productBacklogId);
        return ResponseEntity.ok(userStoryService.getUserStories(productBacklogId, statut, priorite, epicId));
    }

    @GetMapping("/user-stories/{id}")
    public ResponseEntity<UserStoryResponse> getUserStory(@PathVariable Long id) {
        log.debug("GET /api/user-stories/{}", id);
        return ResponseEntity.ok(userStoryService.getUserStory(id));
    }

    @PutMapping("/user-stories/{id}")
    public ResponseEntity<UserStoryResponse> updateUserStory(@PathVariable Long id,
                                                             @Valid @RequestBody UserStoryRequest request) {
        log.debug("PUT /api/user-stories/{}", id);
        return ResponseEntity.ok(userStoryService.updateUserStory(id, request));
    }

    // Exemple : PATCH /api/user-stories/1/status?statut=IN_PROGRESS
    @PatchMapping("/user-stories/{id}/status")
    public ResponseEntity<UserStoryResponse> changeStatus(@PathVariable Long id,
                                                          @RequestParam Statut statut) {
        log.debug("PATCH /api/user-stories/{}/status?statut={}", id, statut);
        return ResponseEntity.ok(userStoryService.changeStatus(id, statut));
    }

    // Exemple : PATCH /api/user-stories/1/rang?rang=2
    @PatchMapping("/user-stories/{id}/rang")
    public ResponseEntity<UserStoryResponse> changeRang(@PathVariable Long id,
                                                        @RequestParam int rang) {
        log.debug("PATCH /api/user-stories/{}/rang?rang={}", id, rang);
        return ResponseEntity.ok(userStoryService.changeRang(id, rang));
    }

    @DeleteMapping("/user-stories/{id}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long id) {
        log.debug("DELETE /api/user-stories/{}", id);
        userStoryService.deleteUserStory(id);
        return ResponseEntity.noContent().build();
    }
}
