package com.taskmaster.dto;

import jakarta.validation.constraints.NotBlank;

public class AiTaskGenerationRequest {

    @NotBlank(message = "Task prompt or title is required")
    private String prompt;

    private String context; // Optional additional context (e.g. project goals)

    public AiTaskGenerationRequest() {
    }

    public AiTaskGenerationRequest(String prompt) {
        this.prompt = prompt;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }
}
