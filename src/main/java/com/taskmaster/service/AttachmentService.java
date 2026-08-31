package com.taskmaster.service;

import com.taskmaster.dto.AttachmentResponse;
import com.taskmaster.entity.Attachment;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.AttachmentRepository;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AttachmentService handles file uploads and downloads attached to tasks.
 * Delegates actual file I/O to FileStorageService.
 */
@Service
@Transactional
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final TaskAccessPolicy taskAccessPolicy;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             TaskRepository taskRepository,
                             UserRepository userRepository,
                             FileStorageService fileStorageService,
                             TaskAccessPolicy taskAccessPolicy) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.taskAccessPolicy = taskAccessPolicy;
    }

    /**
     * Uploads a file and attaches it to a task.
     *
     * @param taskId   the task to attach the file to
     * @param file     the uploaded multipart file
     * @param userId   the authenticated uploader
     * @return metadata about the stored attachment
     */
    public AttachmentResponse uploadAttachment(Long taskId, MultipartFile file, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        taskAccessPolicy.requireViewAccess(task, userId);
        User uploader = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Store the file on disk
        String storedFileName = fileStorageService.storeFile(file);
        String filePath = fileStorageService.getFilePath(storedFileName);

        // Save metadata in DB
        Attachment attachment = new Attachment(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                storedFileName, // store the UUID name, not the full path
                task,
                uploader
        );
        Attachment saved = attachmentRepository.save(attachment);

        String downloadUrl = "/api/v1/attachments/" + saved.getId() + "/download";
        return new AttachmentResponse(saved, downloadUrl);
    }

    /**
     * Lists all attachments for a given task.
     */
    @Transactional(readOnly = true)
    public List<AttachmentResponse> getAttachmentsByTaskId(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        taskAccessPolicy.requireViewAccess(task, userId);
        return attachmentRepository.findByTaskId(taskId)
                .stream()
                .map(a -> new AttachmentResponse(a,
                        "/api/v1/attachments/" + a.getId() + "/download"))
                .collect(Collectors.toList());
    }

    /**
     * Returns the Attachment entity for download purposes.
     */
    @Transactional(readOnly = true)
    public Attachment getAttachmentById(Long attachmentId, Long userId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attachment", "id", attachmentId));
        taskAccessPolicy.requireViewAccess(attachment.getTask(), userId);
        return attachment;
    }

    /**
     * Loads the actual file from disk as a Spring Resource for streaming download.
     */
    public Resource loadFileAsResource(String storedFileName) {
        return fileStorageService.loadFileAsResource(storedFileName);
    }
}
