package com.projet_agile.agile_project_manager.dto.response;

// Données renvoyées au client pour afficher un Product Backlog
public class ProductBacklogResponse {

    private Long id;
    private String nom;
    private Long projectId;

    public ProductBacklogResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }
}
