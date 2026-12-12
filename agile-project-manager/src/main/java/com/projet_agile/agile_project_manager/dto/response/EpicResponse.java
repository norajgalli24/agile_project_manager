package com.projet_agile.agile_project_manager.dto.response;

// Données renvoyées au client pour afficher un Epic
public class EpicResponse {

    private Long id;
    private String titre;
    private String description;
    private boolean parDefaut;
    private Long productBacklogId;

    public EpicResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    public void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }

    public Long getProductBacklogId() {
        return productBacklogId;
    }

    public void setProductBacklogId(Long productBacklogId) {
        this.productBacklogId = productBacklogId;
    }
}
