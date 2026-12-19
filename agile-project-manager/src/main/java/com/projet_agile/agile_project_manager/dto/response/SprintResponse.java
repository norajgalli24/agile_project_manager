package com.projet_agile.agile_project_manager.dto.response;

import com.projet_agile.agile_project_manager.model.enums.StatutSprint;

import java.time.LocalDate;

// Données renvoyées au client pour afficher un Sprint
public class SprintResponse {

    private Long id;
    private String nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutSprint statut;
    private Long projectId;
    private Long sprintBacklogId;

    public SprintResponse() {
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

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutSprint getStatut() {
        return statut;
    }

    public void setStatut(StatutSprint statut) {
        this.statut = statut;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getSprintBacklogId() {
        return sprintBacklogId;
    }

    public void setSprintBacklogId(Long sprintBacklogId) {
        this.sprintBacklogId = sprintBacklogId;
    }
}
