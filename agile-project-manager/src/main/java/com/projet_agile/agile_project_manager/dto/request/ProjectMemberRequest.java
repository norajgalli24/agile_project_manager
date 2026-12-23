package com.projet_agile.agile_project_manager.dto.request;

import com.projet_agile.agile_project_manager.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Données envoyées par le Product Owner pour ajouter un utilisateur au projet avec un rôle
public class ProjectMemberRequest {

    @NotBlank(message = "L'email de l'utilisateur est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role;

    public ProjectMemberRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
