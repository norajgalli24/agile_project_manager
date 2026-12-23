package com.projet_agile.agile_project_manager.mapper;

import com.projet_agile.agile_project_manager.dto.response.ProjectMemberResponse;
import com.projet_agile.agile_project_manager.model.ProjectMember;
import org.springframework.stereotype.Component;

@Component
public class ProjectMemberMapper {

    public ProjectMemberResponse toResponse(ProjectMember member) {
        ProjectMemberResponse response = new ProjectMemberResponse();
        response.setId(member.getId());
        response.setRole(member.getRole());

        if (member.getProject() != null) {
            response.setProjectId(member.getProject().getId());
        }

        if (member.getUser() != null) {
            response.setUserId(member.getUser().getId());
            response.setUserNom(member.getUser().getNom());
            response.setUserEmail(member.getUser().getEmail());
        }

        return response;
    }
}
