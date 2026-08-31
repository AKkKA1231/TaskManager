package com.taskmaster.controller;

import com.taskmaster.dto.ApiResponse;
import com.taskmaster.dto.CommentResponse;
import com.taskmaster.dto.CreateCommentRequest;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CommentController handles comment operations on tasks.
 *
 * Endpoints:
 *   POST   /api/v1/tasks/{taskId}/comments   — add comment
 *   GET    /api/v1/tasks/{taskId}/comments   — list comments
 *   PUT    /api/v1/comments/{id}             — edit comment (author only)
 *   DELETE /api/v1/comments/{id}             — delete comment (author/admin)
 */
@RestController
@Tag(name = "Comments", description = "Task comment threads and discussions")
@SecurityRequirement(name = "bearerAuth")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/api/v1/tasks/{taskId}/comments")
    @Operation(summary = "Add a comment to a task")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        CommentResponse comment = commentService.addComment(taskId, request, currentUser.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added successfully", comment));
    }

    @GetMapping("/api/v1/tasks/{taskId}/comments")
    @Operation(summary = "List all comments for a task")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getTaskComments(
            @PathVariable Long taskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<CommentResponse> comments = commentService.getCommentsByTaskId(
                taskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Comments retrieved", comments));
    }

    @PutMapping("/api/v1/comments/{id}")
    @Operation(summary = "Edit a comment (author only)")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        CommentResponse comment = commentService.updateComment(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Comment updated", comment));
    }

    @DeleteMapping("/api/v1/comments/{id}")
    @Operation(summary = "Delete a comment (author or admin)")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        commentService.deleteComment(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Comment deleted"));
    }
}
