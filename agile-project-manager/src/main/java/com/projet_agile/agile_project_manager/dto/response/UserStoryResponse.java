package com.projet_agile.agile_project_manager.dto.response;

import com.projet_agile.agile_project_manager.model.enums.Priorite;
import com.projet_agile.agile_project_manager.model.enums.Statut;

import java.util.ArrayList;
import java.util.List;

// Données renvoyées au client pour afficher une User Story
public class UserStoryResponse {

    private Long id;
    private String titre;
    private String description;
    private List<CritereAcceptationResponse> criteresAcceptation = new ArrayList<>();
    private Priorite priorite;
    private Integer valeurMetier;
    private Statut statut;
    private Integer storyPoints;
    private Integer rang;
    private Long epicId;
    private String epicTitre;
    private Long sprintBacklogId;

    public UserStoryResponse() {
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

    public List<CritereAcceptationResponse> getCriteresAcceptation() {
        return criteresAcceptation;
    }

    public void setCriteresAcceptation(List<CritereAcceptationResponse> criteresAcceptation) {
        this.criteresAcceptation = criteresAcceptation;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public Integer getValeurMetier() {
        return valeurMetier;
    }

    public void setValeurMetier(Integer valeurMetier) {
        this.valeurMetier = valeurMetier;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public Integer getStoryPoints() {
        return storyPoints;
    }

    public void setStoryPoints(Integer storyPoints) {
        this.storyPoints = storyPoints;
    }

    public Integer getRang() {
        return rang;
    }

    public void setRang(Integer rang) {
        this.rang = rang;
    }

    public Long getEpicId() {
        return epicId;
    }

    public void setEpicId(Long epicId) {
        this.epicId = epicId;
    }

    public String getEpicTitre() {
        return epicTitre;
    }

    public void setEpicTitre(String epicTitre) {
        this.epicTitre = epicTitre;
    }

    public Long getSprintBacklogId() {
        return sprintBacklogId;
    }

    public void setSprintBacklogId(Long sprintBacklogId) {
        this.sprintBacklogId = sprintBacklogId;
    }
}
