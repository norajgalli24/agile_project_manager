package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.CritereAcceptationRequest;
import com.projet_agile.agile_project_manager.dto.response.CritereAcceptationResponse;
import com.projet_agile.agile_project_manager.service.CritereAcceptationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CritereAcceptationController {

    private static final Logger log = LoggerFactory.getLogger(CritereAcceptationController.class);

    private final CritereAcceptationService critereService;

    public CritereAcceptationController(CritereAcceptationService critereService) {
        this.critereService = critereService;
    }

    @PostMapping("/user-stories/{userStoryId}/criteres")
    public ResponseEntity<CritereAcceptationResponse> createCritere(
            @PathVariable Long userStoryId,
            @Valid @RequestBody CritereAcceptationRequest request) {
        log.debug("POST /api/user-stories/{}/criteres", userStoryId);
        CritereAcceptationResponse created = critereService.createCritere(userStoryId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/user-stories/{userStoryId}/criteres")
    public ResponseEntity<List<CritereAcceptationResponse>> getCriteresByUserStory(@PathVariable Long userStoryId) {
        log.debug("GET /api/user-stories/{}/criteres", userStoryId);
        return ResponseEntity.ok(critereService.getCriteresByUserStory(userStoryId));
    }

    @PutMapping("/criteres/{id}")
    public ResponseEntity<CritereAcceptationResponse> updateCritere(
            @PathVariable Long id,
            @Valid @RequestBody CritereAcceptationRequest request) {
        log.debug("PUT /api/criteres/{}", id);
        return ResponseEntity.ok(critereService.updateCritere(id, request));
    }

    // Exemple : PATCH /api/criteres/1/valide?valide=true
    @PatchMapping("/criteres/{id}/valide")
    public ResponseEntity<CritereAcceptationResponse> validerCritere(@PathVariable Long id,
                                                                     @RequestParam boolean valide) {
        log.debug("PATCH /api/criteres/{}/valide?valide={}", id, valide);
        return ResponseEntity.ok(critereService.validerCritere(id, valide));
    }

    @DeleteMapping("/criteres/{id}")
    public ResponseEntity<Void> deleteCritere(@PathVariable Long id) {
        log.debug("DELETE /api/criteres/{}", id);
        critereService.deleteCritere(id);
        return ResponseEntity.noContent().build();
    }
}
