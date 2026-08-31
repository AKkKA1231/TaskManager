package com.taskmaster.dto;

import java.util.List;

public class AiTaskGenerationResponse {
    private String generatedTitle;
    private String generatedDescription;
    private String suggestedPriority;
    private List<String> acceptanceCriteria;
    private List<String> suggestedTags;

    public AiTaskGenerationResponse() {
    }

    public AiTaskGenerationResponse(String generatedTitle, String generatedDescription, String suggestedPriority, List<String> acceptanceCriteria, List<String> suggestedTags) {
        this.generatedTitle = generatedTitle;
        this.generatedDescription = generatedDescription;
        this.suggestedPriority = suggestedPriority;
        this.acceptanceCriteria = acceptanceCriteria;
        this.suggestedTags = suggestedTags;
    }

    public String getGeneratedTitle() {
        return generatedTitle;
    }

    public void setGeneratedTitle(String generatedTitle) {
        this.generatedTitle = generatedTitle;
    }

    public String getGeneratedDescription() {
        return generatedDescription;
    }

    public void setGeneratedDescription(String generatedDescription) {
        this.generatedDescription = generatedDescription;
    }

    public String getSuggestedPriority() {
        return suggestedPriority;
    }

    public void setSuggestedPriority(String suggestedPriority) {
        this.suggestedPriority = suggestedPriority;
    }

    public List<String> getAcceptanceCriteria() {
        return acceptanceCriteria;
    }

    public void setAcceptanceCriteria(List<String> acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria;
    }

    public List<String> getSuggestedTags() {
        return suggestedTags;
    }

    public void setSuggestedTags(List<String> suggestedTags) {
        this.suggestedTags = suggestedTags;
    }
}
