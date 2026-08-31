package com.taskmaster.service;

import com.taskmaster.dto.CreateTaskRequest;
import com.taskmaster.dto.PatchTaskStatusRequest;
import com.taskmaster.dto.TaskResponse;
import com.taskmaster.dto.UpdateTaskRequest;
import com.taskmaster.entity.*;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService Unit Tests")
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private TeamMemberRepository teamMemberRepository;
    @Mock private NotificationService notificationService;

    private TaskService taskService;

    private User creator;
    private User assignee;
    private Task task;

    @BeforeEach
    void setUp() {
        TaskReferenceResolver referenceResolver = new TaskReferenceResolver(userRepository, teamRepository);
        TaskAccessPolicy accessPolicy = new TaskAccessPolicy(userRepository, teamMemberRepository);
        taskService = new TaskService(taskRepository, referenceResolver, accessPolicy, notificationService);

        creator = new User("creator", "creator@test.com", "$2a$hashed", "Creator User");
        creator.setId(1L);
        creator.setRole(Role.ROLE_USER);

        assignee = new User("assignee", "assignee@test.com", "$2a$hashed", "Assignee User");
        assignee.setId(2L);
        assignee.setRole(Role.ROLE_USER);

        task = new Task();
        task.setId(10L);
        task.setTitle("Test Task");
        task.setDescription("A test task description");
        task.setStatus(TaskStatus.OPEN);
        task.setPriority(TaskPriority.MEDIUM);
        task.setCreator(creator);
        task.setAssignee(assignee);
    }

    // ─── Create Tests ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("createTask")
    class CreateTaskTests {

        @Test
        @DisplayName("creates task successfully with required fields")
        void createTask_Success() {
            CreateTaskRequest request = new CreateTaskRequest();
            request.setTitle("New Task");
            request.setDescription("Description of new task");
            request.setDueDate(LocalDateTime.now().plusDays(3));

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
                Task t = inv.getArgument(0);
                t.setId(99L);
                return t;
            });

            TaskResponse result = taskService.createTask(request, 1L);

            assertThat(result).isNotNull();
            assertThat(result.getTitle()).isEqualTo("New Task");
            verify(taskRepository).save(any(Task.class));
        }

        @Test
        @DisplayName("creates task with assignee when assigneeId provided")
        void createTask_WithAssignee() {
            CreateTaskRequest request = new CreateTaskRequest();
            request.setTitle("Task with assignee");
            request.setAssigneeId(2L);

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            TaskResponse result = taskService.createTask(request, 1L);

            assertThat(result.getAssignee()).isNotNull();
            assertThat(result.getAssignee().getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when assigneeId not found")
        void createTask_AssigneeNotFound_Throws() {
            CreateTaskRequest request = new CreateTaskRequest();
            request.setTitle("Task");
            request.setAssigneeId(999L);

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.createTask(request, 1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("defaults status to OPEN and priority to MEDIUM when not provided")
        void createTask_DefaultsApplied() {
            CreateTaskRequest request = new CreateTaskRequest();
            request.setTitle("Default Task");

            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            TaskResponse result = taskService.createTask(request, 1L);

            assertThat(result.getStatus()).isEqualTo(TaskStatus.OPEN);
            assertThat(result.getPriority()).isEqualTo(TaskPriority.MEDIUM);
        }
    }

    // ─── Read Tests ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getTaskById")
    class GetTaskByIdTests {

        @Test
        @DisplayName("returns task when found")
        void getTaskById_Found() {
            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));

            TaskResponse result = taskService.getTaskById(10L, 1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getTitle()).isEqualTo("Test Task");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when task not found")
        void getTaskById_NotFound_Throws() {
            when(taskRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.getTaskById(999L, 1L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Task");
        }
    }

    @Nested
    @DisplayName("getMyTasks")
    class GetMyTasksTests {

        @Test
        @DisplayName("returns paginated tasks assigned to user")
        void getMyTasks_ReturnsPaged() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
            Page<Task> taskPage = new PageImpl<>(List.of(task));
            when(taskRepository.findByAssigneeId(2L, pageable)).thenReturn(taskPage);

            Page<TaskResponse> result = taskService.getMyTasks(2L, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Task");
        }

        @Test
        @DisplayName("returns empty page when no tasks assigned")
        void getMyTasks_EmptyPage() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Task> emptyPage = new PageImpl<>(List.of());
            when(taskRepository.findByAssigneeId(99L, pageable)).thenReturn(emptyPage);

            Page<TaskResponse> result = taskService.getMyTasks(99L, pageable);

            assertThat(result.getTotalElements()).isEqualTo(0);
        }
    }

    // ─── Update Tests ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("updateTask")
    class UpdateTaskTests {

        @Test
        @DisplayName("updates task successfully when requester is creator")
        void updateTask_CreatorCanUpdate() {
            UpdateTaskRequest request = new UpdateTaskRequest();
            request.setTitle("Updated Title");
            request.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            TaskResponse result = taskService.updateTask(10L, request, 1L);

            assertThat(result.getTitle()).isEqualTo("Updated Title");
            assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("throws UnauthorizedAccessException when non-creator tries to update")
        void updateTask_NonCreator_ThrowsUnauthorized() {
            User otherUser = new User("other", "other@test.com", "hash", "Other");
            otherUser.setId(99L);
            otherUser.setRole(Role.ROLE_USER);

            UpdateTaskRequest request = new UpdateTaskRequest();
            request.setTitle("Unauthorized update");

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(99L)).thenReturn(Optional.of(otherUser));

            assertThatThrownBy(() -> taskService.updateTask(10L, request, 99L))
                    .isInstanceOf(UnauthorizedAccessException.class);
        }

        @Test
        @DisplayName("admin can update any task regardless of ownership")
        void updateTask_AdminCanUpdateAny() {
            User admin = new User("admin", "admin@test.com", "hash", "Admin");
            admin.setId(5L);
            admin.setRole(Role.ROLE_ADMIN);

            UpdateTaskRequest request = new UpdateTaskRequest();
            request.setTitle("Admin Updated Title");

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(5L)).thenReturn(Optional.of(admin));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            TaskResponse result = taskService.updateTask(10L, request, 5L);

            assertThat(result.getTitle()).isEqualTo("Admin Updated Title");
        }
    }

    // ─── Patch Status Tests ───────────────────────────────────────────────────

    @Nested
    @DisplayName("patchTaskStatus")
    class PatchTaskStatusTests {

        @Test
        @DisplayName("assignee can update task status")
        void patchStatus_AssigneeCanUpdate() {
            PatchTaskStatusRequest request = new PatchTaskStatusRequest(TaskStatus.COMPLETED);

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            // assignee.getId() == 2L
            TaskResponse result = taskService.patchTaskStatus(10L, request, 2L);

            assertThat(result.getStatus()).isEqualTo(TaskStatus.COMPLETED);
        }

        @Test
        @DisplayName("creator can update task status")
        void patchStatus_CreatorCanUpdate() {
            PatchTaskStatusRequest request = new PatchTaskStatusRequest(TaskStatus.UNDER_REVIEW);

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            // creator.getId() == 1L
            TaskResponse result = taskService.patchTaskStatus(10L, request, 1L);

            assertThat(result.getStatus()).isEqualTo(TaskStatus.UNDER_REVIEW);
        }

        @Test
        @DisplayName("unauthorized user cannot update status")
        void patchStatus_UnrelatedUser_Throws() {
            task.setTeam(null); // no team
            PatchTaskStatusRequest request = new PatchTaskStatusRequest(TaskStatus.COMPLETED);

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

            // userId 99 is neither creator(1) nor assignee(2)
            assertThatThrownBy(() -> taskService.patchTaskStatus(10L, request, 99L))
                    .isInstanceOf(UnauthorizedAccessException.class);
        }
    }

    // ─── Delete Tests ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("deleteTask")
    class DeleteTaskTests {

        @Test
        @DisplayName("creator can delete their own task")
        void deleteTask_CreatorCanDelete() {
            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(1L)).thenReturn(Optional.of(creator));
            doNothing().when(taskRepository).delete(task);

            assertThatCode(() -> taskService.deleteTask(10L, 1L))
                    .doesNotThrowAnyException();

            verify(taskRepository).delete(task);
        }

        @Test
        @DisplayName("throws UnauthorizedAccessException when non-creator tries to delete")
        void deleteTask_NonCreator_Throws() {
            User stranger = new User("stranger", "s@test.com", "hash", "Stranger");
            stranger.setId(77L);
            stranger.setRole(Role.ROLE_USER);

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(77L)).thenReturn(Optional.of(stranger));

            assertThatThrownBy(() -> taskService.deleteTask(10L, 77L))
                    .isInstanceOf(UnauthorizedAccessException.class);

            verify(taskRepository, never()).delete(any(Task.class));
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when task does not exist")
        void deleteTask_NotFound_Throws() {
            when(taskRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.deleteTask(999L, 1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
