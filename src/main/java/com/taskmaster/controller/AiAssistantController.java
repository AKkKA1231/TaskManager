package com.taskmaster.controller;

import com.taskmaster.dto.ApiResponse;
import com.taskmaster.dto.AiTaskGenerationRequest;
import com.taskmaster.dto.AiTaskGenerationResponse;
import com.taskmaster.service.AiAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Assistant", description = "AI-powered task metadata generation endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/generate-task")
    @Operation(summary = "Generate task details", description = "Generates formatted title, description, priority, acceptance criteria, and tags from a user prompt using AI/heuristics.")
    public ResponseEntity<ApiResponse<AiTaskGenerationResponse>> generateTask(@Valid @RequestBody AiTaskGenerationRequest request) {
        AiTaskGenerationResponse response = aiAssistantService.generateTaskDetails(request);
        return ResponseEntity.ok(ApiResponse.success("Task details generated successfully", response));
    }
}
