package com.taskmaster.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmaster.dto.AuthResponse;
import com.taskmaster.dto.LoginRequest;
import com.taskmaster.dto.RegisterRequest;
import com.taskmaster.dto.UserSummaryResponse;
import com.taskmaster.entity.Role;
import com.taskmaster.entity.User;
import com.taskmaster.security.CustomUserDetailsService;
import com.taskmaster.security.JwtAuthenticationEntryPoint;
import com.taskmaster.security.JwtTokenProvider;
import com.taskmaster.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider tokenProvider;

    @MockBean
    private JwtAuthenticationEntryPoint authenticationEntryPoint;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("POST /api/v1/auth/register returns 201 Created")
    void register_Success() throws Exception {
        RegisterRequest req = new RegisterRequest("newuser", "new@test.com", "password123", "New User");
        User user = new User("newuser", "new@test.com", "password123", "New User");
        user.setId(1L);
        UserSummaryResponse summary = new UserSummaryResponse(user);

        when(authService.registerUser(any(RegisterRequest.class))).thenReturn(summary);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("newuser"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login returns 200 OK with Bearer token")
    void login_Success() throws Exception {
        LoginRequest req = new LoginRequest("newuser", "password123");
        User user = new User("newuser", "new@test.com", "hash", "New User");
        user.setId(1L);
        AuthResponse authResp = new AuthResponse("mock.jwt.token", new UserSummaryResponse(user));

        when(authService.loginUser(any(LoginRequest.class))).thenReturn(authResp);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("mock.jwt.token"));
    }
}
