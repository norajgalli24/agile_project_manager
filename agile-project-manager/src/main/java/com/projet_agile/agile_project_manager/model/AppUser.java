package com.projet_agile.agile_project_manager.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_user") // "user" est un mot réservé en SQL
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String motDePasse;

    // Liste simple de textes stockée dans une table annexe automatiquement
    @ElementCollection
    private List<String> competences = new ArrayList<>();

    // Nombre d'heures disponibles par sprint
    private Integer disponibilite;

    // Projets auxquels cet utilisateur participe
    @OneToMany(mappedBy = "user")
    private List<ProjectMember> memberships = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public List<String> getCompetences() {
        return competences;
    }

    public void setCompetences(List<String> competences) {
        this.competences = competences;
    }

    public Integer getDisponibilite() {
        return disponibilite;
    }

    public void setDisponibilite(Integer disponibilite) {
        this.disponibilite = disponibilite;
    }

    public List<ProjectMember> getMemberships() {
        return memberships;
    }

    public void setMemberships(List<ProjectMember> memberships) {
        this.memberships = memberships;
    }

}
