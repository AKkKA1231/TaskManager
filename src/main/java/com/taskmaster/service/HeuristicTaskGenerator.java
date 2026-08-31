package com.taskmaster.service;

import com.taskmaster.dto.AiTaskGenerationRequest;
import com.taskmaster.dto.AiTaskGenerationResponse;
import org.springframework.stereotype.Component;
import java.util.*;

/** Produces deterministic task suggestions without an external provider. */
@Component
public class HeuristicTaskGenerator {
    public AiTaskGenerationResponse generate(AiTaskGenerationRequest request) {
        String prompt = request.getPrompt().trim();
        String lower = prompt.toLowerCase(Locale.ROOT);
        List<String> criteria = criteria(lower, prompt);
        return new AiTaskGenerationResponse(title(prompt), description(prompt, request.getContext(), criteria),
                priority(lower), criteria, tags(lower));
    }

    private String title(String prompt) {
        if (prompt.length() <= 80) {
            return (prompt.substring(0, 1).toUpperCase(Locale.ROOT) + prompt.substring(1))
                    .replaceAll("[.\\s]+$", "");
        }
        return prompt.substring(0, 77) + "...";
    }

    private String priority(String value) {
        if (contains(value, "urgent", "critical", "hotfix", "bug")) return "URGENT";
        if (contains(value, "important", "high", "security", "auth")) return "HIGH";
        if (contains(value, "minor", "low", "documentation", "cleanup")) return "LOW";
        return "MEDIUM";
    }

    private List<String> tags(String value) {
        List<String> result = new ArrayList<>();
        if (contains(value, "bug", "fix")) result.add("bug");
        if (contains(value, "auth", "login", "security")) result.add("security");
        if (contains(value, "api", "backend")) result.add("backend");
        if (contains(value, "ui", "frontend")) result.add("frontend");
        if (value.contains("test")) result.add("testing");
        if (contains(value, "db", "database")) result.add("database");
        return result.isEmpty() ? List.of("task", "general") : result;
    }

    private List<String> criteria(String lower, String prompt) {
        List<String> result = new ArrayList<>();
        result.add("Implement " + prompt);
        if (contains(lower, "api", "backend", "auth")) {
            result.add("Write unit and integration tests covering successful and error flows");
            result.add("Update API documentation / Swagger schemas");
        } else if (contains(lower, "ui", "frontend")) {
            result.add("Verify responsive UI rendering across common screen dimensions");
            result.add("Perform user accessibility and interaction checks");
        } else {
            result.add("Verify functionality meets core project requirements");
            result.add("Conduct code review and pass all automated CI/CD checks");
        }
        return result;
    }

    private String description(String prompt, String context, List<String> criteria) {
        StringBuilder result = new StringBuilder("### Objective\n").append(prompt).append("\n\n");
        if (context != null && !context.isBlank()) result.append("### Context\n").append(context).append("\n\n");
        result.append("### Acceptance Criteria\n");
        criteria.forEach(item -> result.append("- [ ] ").append(item).append('\n'));
        return result.toString();
    }

    private boolean contains(String value, String... candidates) {
        return Arrays.stream(candidates).anyMatch(value::contains);
    }
}
