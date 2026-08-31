package com.taskmaster.service;

import com.taskmaster.dto.AiTaskGenerationRequest;
import com.taskmaster.dto.AiTaskGenerationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.*;

/** Encapsulates the external AI provider's HTTP protocol. */
@Component
public class OpenAiTaskGenerator {
    private final String apiUrl;
    private final RestTemplate restTemplate;
    private final HeuristicTaskGenerator responseNormalizer;

    public OpenAiTaskGenerator(
            @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}") String apiUrl,
            HeuristicTaskGenerator responseNormalizer) {
        this.apiUrl = apiUrl;
        this.restTemplate = new RestTemplate();
        this.responseNormalizer = responseNormalizer;
    }

    public AiTaskGenerationResponse generate(AiTaskGenerationRequest request, String apiKey) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-3.5-turbo");
        body.put("temperature", 0.7);
        body.put("messages", List.of(
                Map.of("role", "system", "content", "Generate project task details as JSON."),
                Map.of("role", "user", "content", userPrompt(request))));
        ResponseEntity<Map> response = restTemplate.postForEntity(
                apiUrl, new HttpEntity<>(body, headers), Map.class);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("AI provider returned an unsuccessful response");
        }
        // Provider output is intentionally normalized until strict JSON schema parsing is added.
        return responseNormalizer.generate(request);
    }

    private String userPrompt(AiTaskGenerationRequest request) {
        return "Prompt: " + request.getPrompt()
                + (request.getContext() == null ? "" : "\nContext: " + request.getContext());
    }
}
