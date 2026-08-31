package com.taskmaster.dto;

import com.taskmaster.entity.TeamRole;
import jakarta.validation.constraints.NotBlank;

public class AddTeamMemberRequest {

    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail;

    private TeamRole role = TeamRole.MEMBER;

    public AddTeamMemberRequest() {
    }

    public AddTeamMemberRequest(String usernameOrEmail, TeamRole role) {
        this.usernameOrEmail = usernameOrEmail;
        this.role = role;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public TeamRole getRole() {
        return role;
    }

    public void setRole(TeamRole role) {
        this.role = role;
    }
}
