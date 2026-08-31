package com.taskmaster.service;

import com.taskmaster.dto.AttachmentResponse;
import com.taskmaster.entity.Attachment;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.repository.AttachmentRepository;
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
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceTest {

    @Mock
    private AttachmentRepository attachmentRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private TaskAccessPolicy taskAccessPolicy;

    @InjectMocks
    private AttachmentService attachmentService;

    private User uploader;
    private Task task;
    private Attachment attachment;

    @BeforeEach
    void setUp() {
        uploader = new User("uploader", "up@test.com", "hash", "Uploader User");
        uploader.setId(1L);

        task = new Task();
        task.setId(10L);
        task.setTitle("Test Task");

        attachment = new Attachment("spec.pdf", "application/pdf", 1024L, "uuid-spec.pdf", task, uploader);
        attachment.setId(50L);
    }

    @Nested
    @DisplayName("uploadAttachment")
    class UploadAttachmentTests {

        @Test
        @DisplayName("uploads file and persists metadata")
        void uploadAttachment_Success() {
            MockMultipartFile file = new MockMultipartFile("file", "spec.pdf", "application/pdf", "dummy content".getBytes());

            when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
            when(userRepository.findById(1L)).thenReturn(Optional.of(uploader));
            when(fileStorageService.storeFile(file)).thenReturn("uuid-spec.pdf");
            when(attachmentRepository.save(any(Attachment.class))).thenReturn(attachment);

            AttachmentResponse response = attachmentService.uploadAttachment(10L, file, 1L);

            assertThat(response).isNotNull();
            assertThat(response.getFileName()).isEqualTo("spec.pdf");
            assertThat(response.getDownloadUrl()).contains("/50/download");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when task missing")
        void uploadAttachment_TaskNotFound_Throws() {
            MockMultipartFile file = new MockMultipartFile("file", "spec.pdf", "application/pdf", "dummy content".getBytes());
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> attachmentService.uploadAttachment(99L, file, 1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
