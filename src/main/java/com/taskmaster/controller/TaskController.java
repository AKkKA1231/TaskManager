package com.taskmaster.controller;

import com.taskmaster.dto.*;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TaskController exposes all task management REST endpoints.
 *
 * Endpoints:
 *   POST   /api/v1/tasks                    — create task
 *   GET    /api/v1/tasks                    — search/list all tasks (with filters + pagination)
 *   GET    /api/v1/tasks/my-tasks           — tasks assigned to current user
 *   GET    /api/v1/tasks/team/{teamId}      — all tasks for a team
 *   GET    /api/v1/tasks/{id}               — get task by ID
 *   PUT    /api/v1/tasks/{id}               — full update (creator/admin only)
 *   PATCH  /api/v1/tasks/{id}/status        — update status only
 *   DELETE /api/v1/tasks/{id}               — delete task (creator/admin only)
 *
 * All endpoints require a valid JWT Bearer token.
 */
@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tasks", description = "Task creation, management, filtering, and status tracking")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final TaskSearchCriteriaFactory criteriaFactory;

    public TaskController(TaskService taskService, TaskSearchCriteriaFactory criteriaFactory) {
        this.taskService = taskService;
        this.criteriaFactory = criteriaFactory;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new task. The authenticated user becomes the task creator.
     * Optionally assign the task to another user and/or link it to a team.
     */
    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TaskResponse task = taskService.createTask(request, currentUser.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", task));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ — Search / Filter
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Lists and searches all tasks with optional filters, pagination, and sorting.
     *
     * Query params:
     *   query      — keyword search in title/description
     *   status     — filter by TaskStatus (OPEN, IN_PROGRESS, UNDER_REVIEW, COMPLETED, CANCELLED)
     *   priority   — filter by TaskPriority (LOW, MEDIUM, HIGH, URGENT)
     *   assigneeId — filter by assignee user ID
     *   teamId     — filter by team ID
     *   dueBefore  — ISO datetime upper bound for dueDate
     *   dueAfter   — ISO datetime lower bound for dueDate
     *   page       — zero-based page number (default: 0)
     *   size       — results per page (default: 10)
     *   sortBy     — field to sort by (default: "createdAt")
     *   sortDir    — "asc" or "desc" (default: "desc")
     */
    @GetMapping
    @Operation(summary = "Search and list tasks with filters and pagination")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getAllTasks(
            @Parameter(description = "Keyword search in title/description")
            @RequestParam(required = false) String query,

            @Parameter(description = "Filter by status: OPEN, IN_PROGRESS, UNDER_REVIEW, COMPLETED, CANCELLED")
            @RequestParam(required = false) String status,

            @Parameter(description = "Filter by priority: LOW, MEDIUM, HIGH, URGENT")
            @RequestParam(required = false) String priority,

            @Parameter(description = "Filter by assignee user ID")
            @RequestParam(required = false) Long assigneeId,

            @Parameter(description = "Filter by team ID")
            @RequestParam(required = false) Long teamId,

            @Parameter(description = "ISO datetime — tasks due before this date")
            @RequestParam(required = false) String dueBefore,

            @Parameter(description = "ISO datetime — tasks due after this date")
            @RequestParam(required = false) String dueAfter,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TaskSearchCriteria criteria = criteriaFactory.create(
                query, status, priority, assigneeId, teamId, dueBefore, dueAfter);

        Page<TaskResponse> tasks = taskService.searchTasks(
                criteria, currentUser.getId(), page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved successfully", tasks));
    }

    /**
     * Returns all tasks currently assigned to the authenticated user,
     * sorted by creation date descending and paginated.
     */
    @GetMapping("/my-tasks")
    @Operation(summary = "Get tasks assigned to the current user")
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getMyTasks(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        org.springframework.data.domain.Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TaskResponse> tasks = taskService.getMyTasks(currentUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success("My tasks retrieved", tasks));
    }

    /**
     * Returns all tasks belonging to a specific team.
     * The authenticated user must be a member of that team.
     */
    @GetMapping("/team/{teamId}")
    @Operation(summary = "Get all tasks for a team (must be a member)")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTeamTasks(
            @PathVariable Long teamId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<TaskResponse> tasks = taskService.getTasksByTeam(teamId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Team tasks retrieved", tasks));
    }

    /**
     * Retrieves a single task by its ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a task by ID")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        TaskResponse task = taskService.getTaskById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Task retrieved", task));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Performs a full update of a task. Only the task creator or admin may call this.
     * All non-null fields in the request body replace existing values.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a task (creator or admin only)")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TaskResponse updated = taskService.updateTask(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", updated));
    }

    /**
     * Updates only the status of a task.
     * The assignee, creator, or any team member can change status.
     *
     * Example request body:
     * { "status": "IN_PROGRESS" }
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status (assignee, creator, or team member)")
    public ResponseEntity<ApiResponse<TaskResponse>> patchTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody PatchTaskStatusRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TaskResponse updated = taskService.patchTaskStatus(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Task status updated to " + updated.getStatus(), updated));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Permanently deletes a task. Only the creator or an admin can delete a task.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task (creator or admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        taskService.deleteTask(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully"));
    }
}
