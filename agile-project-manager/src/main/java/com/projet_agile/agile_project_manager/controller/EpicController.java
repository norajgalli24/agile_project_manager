package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.EpicRequest;
import com.projet_agile.agile_project_manager.dto.response.EpicResponse;
import com.projet_agile.agile_project_manager.service.EpicService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EpicController {

    private static final Logger log = LoggerFactory.getLogger(EpicController.class);

    private final EpicService epicService;

    public EpicController(EpicService epicService) {
        this.epicService = epicService;
    }

    @PostMapping("/product-backlogs/{productBacklogId}/epics")
    public ResponseEntity<EpicResponse> createEpic(@PathVariable Long productBacklogId,
                                                   @Valid @RequestBody EpicRequest request) {
        log.debug("POST /api/product-backlogs/{}/epics", productBacklogId);
        EpicResponse created = epicService.createEpic(productBacklogId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/product-backlogs/{productBacklogId}/epics")
    public ResponseEntity<List<EpicResponse>> getEpicsByBacklog(@PathVariable Long productBacklogId) {
        log.debug("GET /api/product-backlogs/{}/epics", productBacklogId);
        return ResponseEntity.ok(epicService.getEpicsByBacklog(productBacklogId));
    }

    @GetMapping("/epics/{id}")
    public ResponseEntity<EpicResponse> getEpic(@PathVariable Long id) {
        log.debug("GET /api/epics/{}", id);
        return ResponseEntity.ok(epicService.getEpic(id));
    }

    @PutMapping("/epics/{id}")
    public ResponseEntity<EpicResponse> updateEpic(@PathVariable Long id,
                                                   @Valid @RequestBody EpicRequest request) {
        log.debug("PUT /api/epics/{}", id);
        return ResponseEntity.ok(epicService.updateEpic(id, request));
    }

    @DeleteMapping("/epics/{id}")
    public ResponseEntity<Void> deleteEpic(@PathVariable Long id) {
        log.debug("DELETE /api/epics/{}", id);
        epicService.deleteEpic(id);
        return ResponseEntity.noContent().build();
    }
}
