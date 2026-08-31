package com.taskmaster.dto;

import com.taskmaster.entity.Attachment;
import java.time.LocalDateTime;

public class AttachmentResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private Long taskId;
    private UserSummaryResponse uploadedBy;
    private LocalDateTime uploadedAt;
    private String downloadUrl;

    public AttachmentResponse() {
    }

    public AttachmentResponse(Attachment attachment, String downloadUrl) {
        if (attachment != null) {
            this.id = attachment.getId();
            this.fileName = attachment.getFileName();
            this.fileType = attachment.getFileType();
            this.fileSize = attachment.getFileSize();
            if (attachment.getTask() != null) {
                this.taskId = attachment.getTask().getId();
            }
            this.uploadedBy = new UserSummaryResponse(attachment.getUploadedBy());
            this.uploadedAt = attachment.getUploadedAt();
            this.downloadUrl = downloadUrl;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public UserSummaryResponse getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(UserSummaryResponse uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
