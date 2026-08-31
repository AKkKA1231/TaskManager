package com.taskmaster.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmaster.dto.TaskResponse;
import com.taskmaster.entity.Role;
import com.taskmaster.entity.Task;
import com.taskmaster.entity.User;
import com.taskmaster.security.CustomUserDetailsService;
import com.taskmaster.security.JwtAuthenticationEntryPoint;
import com.taskmaster.security.JwtTokenProvider;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @MockBean
    private TaskSearchCriteriaFactory criteriaFactory;

    @MockBean
    private JwtTokenProvider tokenProvider;

    @MockBean
    private JwtAuthenticationEntryPoint authenticationEntryPoint;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private User user;
    private UserPrincipal userPrincipal;
    private Task task;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "test@test.com", "hash", "Test User");
        user.setId(1L);
        user.setRole(Role.ROLE_USER);
        userPrincipal = UserPrincipal.create(user);

        task = new Task();
        task.setId(10L);
        task.setTitle("Test Task");
        task.setCreator(user);

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("GET /api/v1/tasks/{id} returns 200 OK with task details")
    void getTaskById_Success() throws Exception {
        TaskResponse response = new TaskResponse(task);

        when(taskService.getTaskById(10L, 1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/tasks/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.title").value("Test Task"));
    }
}
