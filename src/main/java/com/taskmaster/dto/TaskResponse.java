package com.taskmaster.dto;

import com.taskmaster.entity.Task;
import com.taskmaster.entity.TaskPriority;
import com.taskmaster.entity.TaskStatus;
import java.time.LocalDateTime;

public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private TaskStatus status;
    private TaskPriority priority;
    private String category;
    private UserSummaryResponse creator;
    private UserSummaryResponse assignee;
    private Long teamId;
    private String teamName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TaskResponse() {
    }

    public TaskResponse(Task task) {
        if (task != null) {
            this.id = task.getId();
            this.title = task.getTitle();
            this.description = task.getDescription();
            this.dueDate = task.getDueDate();
            this.status = task.getStatus();
            this.priority = task.getPriority();
            this.category = task.getCategory();
            this.creator = new UserSummaryResponse(task.getCreator());
            this.assignee = task.getAssignee() != null ? new UserSummaryResponse(task.getAssignee()) : null;
            if (task.getTeam() != null) {
                this.teamId = task.getTeam().getId();
                this.teamName = task.getTeam().getName();
            }
            this.createdAt = task.getCreatedAt();
            this.updatedAt = task.getUpdatedAt();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public UserSummaryResponse getCreator() {
        return creator;
    }

    public void setCreator(UserSummaryResponse creator) {
        this.creator = creator;
    }

    public UserSummaryResponse getAssignee() {
        return assignee;
    }

    public void setAssignee(UserSummaryResponse assignee) {
        this.assignee = assignee;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
