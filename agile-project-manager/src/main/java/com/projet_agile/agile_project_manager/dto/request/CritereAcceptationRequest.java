package com.projet_agile.agile_project_manager.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Données envoyées par le client pour ajouter ou modifier un critère d'acceptation
public class CritereAcceptationRequest {

    @NotBlank(message = "La description du critère d'acceptation est obligatoire")
    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    public CritereAcceptationRequest() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
