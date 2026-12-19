package com.projet_agile.agile_project_manager.dto.response;

import com.projet_agile.agile_project_manager.model.enums.Statut;

// Données renvoyées au client pour afficher une tâche
public class TaskResponse {

    private Long id;
    private String titre;
    private String description;
    private Statut statut;
    private Long userStoryId;
    private Long assigneeId;
    private String assigneeNom;

    public TaskResponse() {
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

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Long getUserStoryId() {
        return userStoryId;
    }

    public void setUserStoryId(Long userStoryId) {
        this.userStoryId = userStoryId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getAssigneeNom() {
        return assigneeNom;
    }

    public void setAssigneeNom(String assigneeNom) {
        this.assigneeNom = assigneeNom;
    }
}
