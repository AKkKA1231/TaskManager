package com.taskmaster.service;

import com.taskmaster.dto.CommentResponse;
import com.taskmaster.dto.CreateCommentRequest;
import com.taskmaster.entity.*;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.CommentRepository;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CommentService handles comment CRUD on tasks.
 *
 * After a comment is created, a COMMENT_ADDED notification is sent
 * to the task assignee (if different from the comment author).
 */
@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final TaskAccessPolicy taskAccessPolicy;

    public CommentService(CommentRepository commentRepository,
                          TaskRepository taskRepository,
                          UserRepository userRepository,
                          NotificationService notificationService,
                          TaskAccessPolicy taskAccessPolicy) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.taskAccessPolicy = taskAccessPolicy;
    }

    /**
     * Adds a comment to a task and sends a notification to the task assignee.
     */
    public CommentResponse addComment(Long taskId, CreateCommentRequest request, Long authorId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        taskAccessPolicy.requireViewAccess(task, authorId);
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", authorId));

        Comment comment = new Comment(request.getContent(), task, author);
        Comment saved = commentRepository.save(comment);

        // Notify the task assignee (if there is one and it's not the comment author)
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(authorId)) {
            notificationService.sendNotification(
                    task.getAssignee().getId(),
                    "New comment on: " + task.getTitle(),
                    author.getUsername() + " commented: \"" +
                            truncate(request.getContent(), 80) + "\"",
                    NotificationType.COMMENT_ADDED,
                    task.getId()
            );
        }

        // Also notify the task creator (if different from both author and assignee)
        if (task.getCreator() != null
                && !task.getCreator().getId().equals(authorId)
                && (task.getAssignee() == null || !task.getCreator().getId().equals(task.getAssignee().getId()))) {
            notificationService.sendNotification(
                    task.getCreator().getId(),
                    "New comment on your task: " + task.getTitle(),
                    author.getUsername() + " commented: \"" +
                            truncate(request.getContent(), 80) + "\"",
                    NotificationType.COMMENT_ADDED,
                    task.getId()
            );
        }

        return new CommentResponse(saved);
    }

    /**
     * Returns all comments for a task, ordered by creation date ascending.
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTaskId(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        taskAccessPolicy.requireViewAccess(task, userId);
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId)
                .stream()
                .map(CommentResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Updates a comment. Only the original author can edit.
     */
    public CommentResponse updateComment(Long commentId, CreateCommentRequest request, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        if (!comment.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Only the comment author can edit this comment");
        }

        comment.setContent(request.getContent());
        Comment saved = commentRepository.save(comment);
        return new CommentResponse(saved);
    }

    /**
     * Deletes a comment. Author or ROLE_ADMIN can delete.
     */
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        boolean isAuthor = comment.getAuthor().getId().equals(userId);
        boolean isAdmin = user.getRole() == Role.ROLE_ADMIN;

        if (!isAuthor && !isAdmin) {
            throw new UnauthorizedAccessException(
                    "Only the comment author or an admin can delete this comment");
        }

        commentRepository.delete(comment);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "...";
    }
}
