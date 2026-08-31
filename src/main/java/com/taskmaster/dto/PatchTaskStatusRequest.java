package com.taskmaster.dto;

import com.taskmaster.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class PatchTaskStatusRequest {

    @NotNull(message = "Status is required")
    private TaskStatus status;

    public PatchTaskStatusRequest() {
    }

    public PatchTaskStatusRequest(TaskStatus status) {
        this.status = status;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
