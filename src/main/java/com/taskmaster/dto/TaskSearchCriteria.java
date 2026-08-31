package com.taskmaster.dto;

import com.taskmaster.entity.TaskPriority;
import com.taskmaster.entity.TaskStatus;
import java.time.LocalDateTime;

public class TaskSearchCriteria {
    private String query;
    private TaskStatus status;
    private TaskPriority priority;
    private Long assigneeId;
    private Long creatorId;
    private Long teamId;
    private LocalDateTime dueBefore;
    private LocalDateTime dueAfter;
    private Long viewerId;
    private boolean viewerAdmin;

    public TaskSearchCriteria() {
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public LocalDateTime getDueBefore() {
        return dueBefore;
    }

    public void setDueBefore(LocalDateTime dueBefore) {
        this.dueBefore = dueBefore;
    }

    public LocalDateTime getDueAfter() {
        return dueAfter;
    }

    public void setDueAfter(LocalDateTime dueAfter) {
        this.dueAfter = dueAfter;
    }

    public Long getViewerId() { return viewerId; }
    public void setViewerId(Long viewerId) { this.viewerId = viewerId; }
    public boolean isViewerAdmin() { return viewerAdmin; }
    public void setViewerAdmin(boolean viewerAdmin) { this.viewerAdmin = viewerAdmin; }
}
