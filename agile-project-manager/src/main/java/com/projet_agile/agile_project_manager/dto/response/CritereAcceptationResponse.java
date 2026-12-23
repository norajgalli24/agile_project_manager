package com.projet_agile.agile_project_manager.dto.response;

// Données renvoyées au client pour afficher un critère d'acceptation
public class CritereAcceptationResponse {

    private Long id;
    private String description;
    private boolean valide;
    private Long userStoryId;

    public CritereAcceptationResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isValide() {
        return valide;
    }

    public void setValide(boolean valide) {
        this.valide = valide;
    }

    public Long getUserStoryId() {
        return userStoryId;
    }

    public void setUserStoryId(Long userStoryId) {
        this.userStoryId = userStoryId;
    }
}
