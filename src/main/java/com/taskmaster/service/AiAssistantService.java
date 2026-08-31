package com.taskmaster.service;

import com.taskmaster.dto.AiTaskGenerationRequest;
import com.taskmaster.dto.AiTaskGenerationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Chooses the configured AI provider and guarantees a local fallback. */
@Service
public class AiAssistantService {
    private final String apiKey;
    private final OpenAiTaskGenerator openAiGenerator;
    private final HeuristicTaskGenerator heuristicGenerator;

    public AiAssistantService(@Value("${openai.api.key:}") String apiKey,
                              OpenAiTaskGenerator openAiGenerator,
                              HeuristicTaskGenerator heuristicGenerator) {
        this.apiKey = apiKey;
        this.openAiGenerator = openAiGenerator;
        this.heuristicGenerator = heuristicGenerator;
    }

    public AiTaskGenerationResponse generateTaskDetails(AiTaskGenerationRequest request) {
        if (apiKey == null || apiKey.isBlank()) return heuristicGenerator.generate(request);
        try {
            return openAiGenerator.generate(request, apiKey);
        } catch (RuntimeException exception) {
            // AI assistance is optional; provider failures must not block task creation.
            return heuristicGenerator.generate(request);
        }
    }
}
