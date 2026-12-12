package com.projet_agile.agile_project_manager.model;

import com.projet_agile.agile_project_manager.model.enums.StatutSprint;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "sprints")
public class Sprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutSprint statut = StatutSprint.PLANIFIE;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    // 1 Sprint possède exactement 1 SprintBacklog (composition)
    @OneToOne(mappedBy = "sprint", cascade = CascadeType.ALL, orphanRemoval = true)
    private SprintBacklog sprintBacklog;

    public Long getId() {
        return id;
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

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public SprintBacklog getSprintBacklog() {
        return sprintBacklog;
    }

    public void setSprintBacklog(SprintBacklog sprintBacklog) {
        this.sprintBacklog = sprintBacklog;
    }
}
