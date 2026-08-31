package com.taskmaster.dto;

import com.taskmaster.entity.TeamMember;
import com.taskmaster.entity.TeamRole;
import java.time.LocalDateTime;

public class TeamMemberResponse {
    private Long id;
    private UserSummaryResponse user;
    private TeamRole role;
    private LocalDateTime joinedAt;

    public TeamMemberResponse() {
    }

    public TeamMemberResponse(TeamMember member) {
        if (member != null) {
            this.id = member.getId();
            this.user = new UserSummaryResponse(member.getUser());
            this.role = member.getRole();
            this.joinedAt = member.getJoinedAt();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public void setUser(UserSummaryResponse user) {
        this.user = user;
    }

    public TeamRole getRole() {
        return role;
    }

    public void setRole(TeamRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
