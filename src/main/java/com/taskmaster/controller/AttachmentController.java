package com.taskmaster.controller;

import com.taskmaster.dto.ApiResponse;
import com.taskmaster.dto.AttachmentResponse;
import com.taskmaster.entity.Attachment;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * AttachmentController handles file upload/download for tasks.
 *
 * Endpoints:
 *   POST /api/v1/tasks/{taskId}/attachments      — upload file
 *   GET  /api/v1/tasks/{taskId}/attachments      — list attachments
 *   GET  /api/v1/attachments/{id}/download       — stream file download
 */
@RestController
@Tag(name = "Attachments", description = "File attachments for tasks")
@SecurityRequirement(name = "bearerAuth")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping(value = "/api/v1/tasks/{taskId}/attachments",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file attachment to a task")
    public ResponseEntity<ApiResponse<AttachmentResponse>> uploadAttachment(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        AttachmentResponse attachment = attachmentService.uploadAttachment(
                taskId, file, currentUser.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("File uploaded successfully", attachment));
    }

    @GetMapping("/api/v1/tasks/{taskId}/attachments")
    @Operation(summary = "List all attachments for a task")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> getTaskAttachments(
            @PathVariable Long taskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<AttachmentResponse> attachments = attachmentService.getAttachmentsByTaskId(
                taskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Attachments retrieved", attachments));
    }

    @GetMapping("/api/v1/attachments/{id}/download")
    @Operation(summary = "Download an attachment file")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Attachment attachment = attachmentService.getAttachmentById(id, currentUser.getId());
        Resource resource = attachmentService.loadFileAsResource(attachment.getFilePath());

        String contentType = attachment.getFileType() != null
                ? attachment.getFileType()
                : "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\"")
                .body(resource);
    }
}
