package com.projet_agile.agile_project_manager.dto.response;

import com.projet_agile.agile_project_manager.model.enums.Role;

// Données renvoyées au client pour afficher un membre d'un projet
public class ProjectMemberResponse {

    private Long id;
    private Long projectId;
    private Long userId;
    private String userNom;
    private String userEmail;
    private Role role;

    public ProjectMemberResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserNom() {
        return userNom;
    }

    public void setUserNom(String userNom) {
        this.userNom = userNom;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
