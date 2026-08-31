package com.taskmaster.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApiConfig sets up the Swagger/OpenAPI 3.0 documentation.
 * - Defines API metadata (title, version, description)
 * - Configures JWT Bearer auth scheme so Swagger UI shows an "Authorize" button
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "TaskMaster API",
                version = "1.0.0",
                description = """
                        TaskMaster — Collaborative Task Tracking & Management Backend.

                        **Auth Flow:**
                        1. `POST /api/v1/auth/register` — create account
                        2. `POST /api/v1/auth/login` — get JWT token
                        3. Click **Authorize** → paste token → all protected endpoints are unlocked

                        **Features:** Tasks · Teams · Comments · Attachments · Real-Time Notifications · AI Assistant
                        """,
                contact = @Contact(name = "TaskMaster Team", email = "support@taskmaster.com")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Paste your JWT token (without 'Bearer' prefix) obtained from POST /api/v1/auth/login"
)
public class OpenApiConfig {
    // Configuration is entirely annotation-driven
}
