package com.projet_agile.agile_project_manager.controller;

import com.projet_agile.agile_project_manager.dto.request.ProjectMemberRequest;
import com.projet_agile.agile_project_manager.dto.response.ProjectMemberResponse;
import com.projet_agile.agile_project_manager.model.enums.Role;
import com.projet_agile.agile_project_manager.service.ProjectMemberService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private static final Logger log = LoggerFactory.getLogger(ProjectMemberController.class);

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(ProjectMemberService projectMemberService) {
        this.projectMemberService = projectMemberService;
    }

    @PostMapping
    public ResponseEntity<ProjectMemberResponse> addMember(@PathVariable Long projectId,
                                                           @Valid @RequestBody ProjectMemberRequest request) {
        log.debug("POST /api/projects/{}/members", projectId);
        ProjectMemberResponse created = projectMemberService.addMember(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getMembers(@PathVariable Long projectId) {
        log.debug("GET /api/projects/{}/members", projectId);
        return ResponseEntity.ok(projectMemberService.getMembers(projectId));
    }

    // Exemple : PATCH /api/projects/1/members/2/role?role=SCRUM_MASTER
    @PatchMapping("/{memberId}/role")
    public ResponseEntity<ProjectMemberResponse> updateRole(@PathVariable Long projectId,
                                                            @PathVariable Long memberId,
                                                            @RequestParam Role role) {
        log.debug("PATCH /api/projects/{}/members/{}/role?role={}", projectId, memberId, role);
        return ResponseEntity.ok(projectMemberService.updateRole(projectId, memberId, role));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long projectId,
                                             @PathVariable Long memberId) {
        log.debug("DELETE /api/projects/{}/members/{}", projectId, memberId);
        projectMemberService.removeMember(projectId, memberId);
        return ResponseEntity.noContent().build();
    }
}
