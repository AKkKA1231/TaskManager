package com.taskmaster.service;

import com.taskmaster.dto.*;
import com.taskmaster.entity.*;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TaskService handles all business logic for task management.
 *
 * Operations:
 *  - Create task (with optional assignee and team resolution)
 *  - Get task by ID
 *  - Get tasks for the current user (assigned to me)
 *  - Search & filter tasks with pagination and sorting
 *  - Full update of a task (creator or admin only)
 *  - Patch task status (assignee, creator, or team member)
 *  - Delete task (creator or admin only)
 */
@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskReferenceResolver referenceResolver;
    private final TaskAccessPolicy accessPolicy;
    private final NotificationService notificationService;

    public TaskService(TaskRepository taskRepository,
                       TaskReferenceResolver referenceResolver,
                       TaskAccessPolicy accessPolicy,
                       NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.referenceResolver = referenceResolver;
        this.accessPolicy = accessPolicy;
        this.notificationService = notificationService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new task for the authenticated user.
     * Resolves optional assignee and team references by their IDs.
     *
     * @param request   task creation payload
     * @param creatorId ID of the authenticated user creating the task
     * @return the persisted task as a TaskResponse DTO
     */
    public TaskResponse createTask(CreateTaskRequest request, Long creatorId) {
        User creator = referenceResolver.user(creatorId);

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.OPEN);
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setCategory(request.getCategory());
        task.setCreator(creator);

        // Resolve optional assignee
        if (request.getAssigneeId() != null) {
            task.setAssignee(referenceResolver.assignee(request.getAssigneeId()));
        }

        // Resolve optional team — validate membership
        if (request.getTeamId() != null) {
            Team team = referenceResolver.team(request.getTeamId());
            accessPolicy.requireTeamMembership(team.getId(), creatorId);
            if (request.getAssigneeId() != null) {
                accessPolicy.requireTeamMembership(team.getId(), request.getAssigneeId());
            }
            task.setTeam(team);
        }

        Task saved = taskRepository.save(task);
        if (saved.getAssignee() != null && !saved.getAssignee().getId().equals(creatorId)) {
            notificationService.sendNotification(saved.getAssignee().getId(),
                    "New task assigned", "You were assigned: " + saved.getTitle(),
                    NotificationType.TASK_ASSIGNED, saved.getId());
        }
        return new TaskResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Retrieves a single task by its ID.
     *
     * @param taskId task primary key
     * @return TaskResponse DTO
     * @throws ResourceNotFoundException if no task with the given ID exists
     */
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        accessPolicy.requireViewAccess(task, userId);
        return new TaskResponse(task);
    }

    /**
     * Returns all tasks assigned to the authenticated user, with pagination.
     *
     * @param userId   authenticated user ID
     * @param pageable pagination/sort parameters
     * @return paged list of TaskResponse DTOs
     */
    @Transactional(readOnly = true)
    public Page<TaskResponse> getMyTasks(Long userId, Pageable pageable) {
        return taskRepository.findByAssigneeId(userId, pageable)
                .map(TaskResponse::new);
    }

    /**
     * Searches tasks using dynamic criteria with pagination and sorting.
     * Any combination of filters can be applied simultaneously.
     *
     * @param criteria  search and filter parameters
     * @param page      zero-based page number
     * @param size      page size (max records per page)
     * @param sortBy    field name to sort by (e.g. "createdAt", "dueDate", "priority")
     * @param sortDir   sort direction: "asc" or "desc"
     * @return paged list of matching TaskResponse DTOs
     */
    @Transactional(readOnly = true)
    public Page<TaskResponse> searchTasks(TaskSearchCriteria criteria,
                                          Long userId,
                                          int page, int size,
                                          String sortBy, String sortDir) {
        User viewer = referenceResolver.user(userId);
        criteria.setViewerId(userId);
        criteria.setViewerAdmin(viewer.getRole() == Role.ROLE_ADMIN);
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<Task> spec = new TaskSpecification(criteria);

        return taskRepository.findAll(spec, pageable)
                .map(TaskResponse::new);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Performs a full update of a task. Only the task creator or an admin can update.
     * All provided non-null fields replace the existing values.
     *
     * @param taskId    ID of the task to update
     * @param request   update payload
     * @param userId    authenticated user ID (must be creator or admin)
     * @return updated TaskResponse DTO
     * @throws UnauthorizedAccessException if requester is not creator or admin
     */
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        // Authorization — only creator or admin can do a full update
        accessPolicy.requireCreatorOrAdmin(task, userId);

        Long previousAssigneeId = task.getAssignee() == null ? null : task.getAssignee().getId();

        // Apply updates — only overwrite if new value is provided
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getCategory() != null) {
            task.setCategory(request.getCategory());
        }

        // Re-assign assignee if a new assigneeId is given
        if (request.getAssigneeId() != null) {
            task.setAssignee(referenceResolver.assignee(request.getAssigneeId()));
        }

        // Re-assign team if a new teamId is given
        if (request.getTeamId() != null) {
            Team team = referenceResolver.team(request.getTeamId());
            if (request.getAssigneeId() != null) {
                accessPolicy.requireTeamMembership(team.getId(), request.getAssigneeId());
            }
            task.setTeam(team);
        }

        Task saved = taskRepository.save(task);
        if (saved.getAssignee() != null) {
            boolean newlyAssigned = !saved.getAssignee().getId().equals(previousAssigneeId);
            notificationService.sendNotification(saved.getAssignee().getId(),
                    newlyAssigned ? "New task assigned" : "Task updated",
                    (newlyAssigned ? "You were assigned: " : "Task updated: ") + saved.getTitle(),
                    newlyAssigned ? NotificationType.TASK_ASSIGNED : NotificationType.TASK_UPDATED,
                    saved.getId());
        }
        return new TaskResponse(saved);
    }

    /**
     * Patches only the status field of a task.
     * Any authenticated user who is the assignee, creator, or a team member can update status.
     *
     * @param taskId  ID of the task
     * @param request new status
     * @param userId  authenticated user ID
     * @return updated TaskResponse DTO
     */
    public TaskResponse patchTaskStatus(Long taskId, PatchTaskStatusRequest request, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        accessPolicy.requireStatusUpdateAccess(task, userId);

        task.setStatus(request.getStatus());
        Task saved = taskRepository.save(task);
        if (saved.getAssignee() != null && !saved.getAssignee().getId().equals(userId)) {
            notificationService.sendNotification(saved.getAssignee().getId(),
                    "Task status updated",
                    saved.getTitle() + " is now " + saved.getStatus().name().replace('_', ' '),
                    NotificationType.TASK_UPDATED, saved.getId());
        }
        return new TaskResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Deletes a task permanently. Only the creator or an admin can delete a task.
     *
     * @param taskId ID of the task to delete
     * @param userId authenticated user ID
     * @throws UnauthorizedAccessException if requester is not creator or admin
     */
    public void deleteTask(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        accessPolicy.requireCreatorOrAdmin(task, userId);
        taskRepository.delete(task);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns a flat list of all tasks belonging to a specific team.
     *
     * @param teamId  team ID
     * @param userId  authenticated user (must be a team member)
     * @return list of TaskResponse DTOs
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByTeam(Long teamId, Long userId) {
        accessPolicy.requireTeamMembership(teamId, userId);
        return taskRepository.findByTeamId(teamId)
                .stream()
                .map(TaskResponse::new)
                .collect(Collectors.toList());
    }
}
