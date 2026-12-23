package com.projet_agile.agile_project_manager.dto.request;

import com.projet_agile.agile_project_manager.model.enums.Priorite;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Données envoyées par le client pour créer ou modifier une User Story
public class UserStoryRequest {

    @NotBlank(message = "Le titre de la User Story est obligatoire")
    @Size(max = 255, message = "Le titre ne doit pas dépasser 255 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    // Optionnel : liste des critères d'acceptation de la story (ex. ["Critère 1", "Critère 2"])
    private List<@NotBlank(message = "Un critère d'acceptation ne peut pas être vide")
                 @Size(max = 1000, message = "Un critère ne doit pas dépasser 1000 caractères") String> criteresAcceptation;

    @NotNull(message = "La priorité MoSCoW est obligatoire")
    private Priorite priorite;

    @Min(value = 0, message = "La valeur métier doit être positive ou nulle")
    private Integer valeurMetier;

    @Min(value = 1, message = "Les story points doivent être au moins égaux à 1")
    private Integer storyPoints;

    private Integer rang;

    // Optionnel : s'il est null, le service choisira l'Epic par défaut du ProductBacklog
    private Long epicId;

    public UserStoryRequest() {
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

    public List<String> getCriteresAcceptation() {
        return criteresAcceptation;
    }

    public void setCriteresAcceptation(List<String> criteresAcceptation) {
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
}
