package com.taskmaster.dto;

import com.taskmaster.entity.Team;
import java.time.LocalDateTime;
import java.util.List;

public class TeamResponse {
    private Long id;
    private String name;
    private String description;
    private UserSummaryResponse owner;
    private List<TeamMemberResponse> members;
    private LocalDateTime createdAt;

    public TeamResponse() {
    }

    public TeamResponse(Team team) {
        if (team != null) {
            this.id = team.getId();
            this.name = team.getName();
            this.description = team.getDescription();
            this.owner = new UserSummaryResponse(team.getOwner());
            this.createdAt = team.getCreatedAt();
        }
    }

    public TeamResponse(Team team, List<TeamMemberResponse> members) {
        this(team);
        this.members = members;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UserSummaryResponse getOwner() {
        return owner;
    }

    public void setOwner(UserSummaryResponse owner) {
        this.owner = owner;
    }

    public List<TeamMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<TeamMemberResponse> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
