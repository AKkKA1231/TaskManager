package com.taskmaster.service;

import com.taskmaster.dto.CommentResponse;
import com.taskmaster.dto.CreateCommentRequest;
import com.taskmaster.entity.*;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.CommentRepository;
import com.taskmaster.repository.TaskRepository;
import com.taskmaster.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private TaskAccessPolicy taskAccessPolicy;

    @InjectMocks
    private CommentService commentService;

    private User author;
    private User assignee;
    private Task task;
    private Comment comment;

    @BeforeEach
    void setUp() {
        author = new User("author", "author@test.com", "hash", "Author User");
        author.setId(1L);

        assignee = new User("assignee", "assignee@test.com", "hash", "Assignee User");
        assignee.setId(2L);

        task = new Task();
        task.setId(10L);
        task.setTitle("Test Task");
        task.setAssignee(assignee);

        comment = new Comment("Great task!", task, author);
        comment.setId(100L);
    }

    @Nested
    @DisplayName("addComment")
    class AddCommentTests {

        @Test
        @DisplayName("adds comment and triggers notification to assignee")
        void addComment_Success() {
            CreateCommentRequest req = new CreateCommentRequest("Great task!");

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(1L)).thenReturn(Optional.of(author));
            when(commentRepository.save(any(Comment.class))).thenReturn(comment);

            CommentResponse response = commentService.addComment(10L, req, 1L);

            assertThat(response).isNotNull();
            assertThat(response.getContent()).isEqualTo("Great task!");
            verify(notificationService).sendNotification(eq(2L), anyString(), anyString(), eq(NotificationType.COMMENT_ADDED), eq(10L));
        }
    }

    @Nested
    @DisplayName("updateComment")
    class UpdateCommentTests {

        @Test
        @DisplayName("throws UnauthorizedAccessException when non-author edits")
        void updateComment_NonAuthor_Throws() {
            CreateCommentRequest req = new CreateCommentRequest("Updated content");
            when(commentRepository.findById(100L)).thenReturn(Optional.of(comment));

            assertThatThrownBy(() -> commentService.updateComment(100L, req, 99L))
                    .isInstanceOf(UnauthorizedAccessException.class);
        }
    }
}
