package com.projet_agile.agile_project_manager.dto.response;

// Données renvoyées au client lorsqu'il consulte ou crée un projet
public class ProjectResponse {

    private Long id;
    private String nom;
    private String description;
    private Long productBacklogId;

    public ProjectResponse() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getProductBacklogId() {
        return productBacklogId;
    }

    public void setProductBacklogId(Long productBacklogId) {
        this.productBacklogId = productBacklogId;
    }
}
