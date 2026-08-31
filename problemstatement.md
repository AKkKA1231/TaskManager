# Problem Statement: TaskMaster - Collaborative Task Tracking & Management Backend Platform

## 1. Executive Summary
Modern software engineering and cross-functional teams face persistent challenges in coordinating workflows, tracking deliverables, assigning responsibilities, and maintaining context across projects. Existing light task tools either lack multi-tenant project/team structure or fail to provide robust audit trails, file attachment capabilities, search filters, real-time activity updates, and AI-assisted task breakdown.

**TaskMaster** is a high-performance, enterprise-grade Java Spring Boot RESTful API backend system designed to manage team tasks, project collaborations, user access security via JWT, real-time WebSocket/SSE notification pipelines, file management for task attachments, and Generative AI-powered task description and summary generation.

---

## 2. Business & Functional Requirements

### 2.1 User Authentication & Account Management
- **Registration & Security**: Secure user registration with email validation, unique username constraints, and BCrypt password hashing ($2a$ family).
- **Authentication**: Stateless JSON Web Token (JWT) issuing upon authentication, token validation filters, and secure logout token revocation handling.
- **User Profile Management**: Endpoints for viewing user profiles, updating personal info (full name, bio, avatar URL), changing passwords, and viewing assigned task statistics.

### 2.2 Project & Team Collaboration
- **Team/Project Lifecycle**: Users can create teams/projects, designate owners/admins, and invite members by email/username with specified roles (`OWNER`, `ADMIN`, `MEMBER`).
- **Team Membership**: Support for accepting/declining invites, listing team members, removing members, and transferring project ownership.

### 2.3 Comprehensive Task Management
- **Task Attributes**: Title, detailed description, due date (ISO-8601 UTC timestamp), priority (`LOW`, `MEDIUM`, `HIGH`, `URGENT`), status (`OPEN`, `IN_PROGRESS`, `UNDER_REVIEW`, `COMPLETED`, `CANCELLED`), category/labeling, creator ID, assignee ID, team/project ID.
- **CRUD Operations**: Full REST endpoints to create, read, update, patch status, and delete tasks.
- **Advanced Search & Filtering**: Multi-parameter search queries (by keyword in title/description), filtering by status, priority, assignee, due date range, and team ID, along with dynamic multi-field sorting and pagination (`page`, `size`, `sort`).

### 2.4 Task Collaboration (Comments & Attachments)
- **Comment Threads**: Rich comments on tasks supporting author attribution, timestamps, and edit/delete permissions.
- **File Attachments**: File upload handling (images, PDF, documents) associated with tasks, stored with metadata (filename, content type, size, storage path/URI), with secure streaming download endpoints.

### 2.5 Real-Time Notifications & WebSocket/SSE Subscriptions
- **Event-Driven Notifications**: Automatic generation of notification events when a task is assigned, updated, commented on, or completed.
- **Real-Time Push**: WebSocket (STOMP) & Server-Sent Events (SSE) endpoints streaming real-time notifications directly to active client sessions.

### 2.6 Generative AI Assistant Extension
- **AI Task Description & Summary Generation**: Endpoint enabling users to auto-generate structured task descriptions, acceptance criteria, or concise task summaries using standard AI models (Spring AI / OpenAI API with smart configurable fallback fallback generator when API key is unconfigured).

---

## 3. Non-Functional Requirements & Architecture Standards
- **Framework & Language**: Java 21+ with Spring Boot 3.x, Maven/Gradle build configuration.
- **Database Persistence**: Relational database (H2 for development/testing, PostgreSQL/MySQL ready with Liquibase/Flyway schema migrations).
- **API Standards**: Strict RESTful architecture with appropriate HTTP methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), HTTP status codes (`200`, `201`, `204`, `400`, `401`, `403`, `404`, `500`), and standardized error response bodies (`RFC 7807 Problem Details`).
- **Security & RBAC**: Spring Security standard filters, Method Security (`@PreAuthorize`), CORS configuration, and XSS/SQL Injection protections.
- **API Documentation**: Automated OpenAPI 3.0 / Swagger UI interface.
- **Automated Testing**: Unit test coverage for services and controllers (`JUnit 5`, `Mockito`, `@WebMvcTest`, `@SpringBootTest`).

---

## 4. Primary User Stories

1. **User Sign Up**: As a new user, I want to create an account with email and password so that I can securely log into TaskMaster.
2. **User Authentication**: As a registered user, I want to log in using my credentials to receive a JWT bearer token.
3. **Profile Control**: As an authenticated user, I want to view and update my profile details and security settings.
4. **Team Creation**: As a team lead, I want to create a new team project and invite members with roles.
5. **Task Creation**: As a project member, I want to create a task specifying title, description, priority, due date, and initial assignee.
6. **Task Assignment & Reassignment**: As a team lead/member, I want to assign or reassign tasks to team members.
7. **Task Status Tracking**: As an assignee, I want to update task status from `OPEN` to `IN_PROGRESS` and `COMPLETED`.
8. **Task Discovery**: As a user, I want to filter tasks by status/priority and perform keyword searches to find relevant work items quickly.
9. **Comments & Discussion**: As a team collaborator, I want to post comments on a task to discuss progress and blockers.
10. **Attachment Upload & View**: As a collaborator, I want to upload relevant specification files or design mockups to a task and download them.
11. **Real-time Alerting**: As an assigned team member, I want to receive real-time notifications when a task is updated or assigned to me.
12. **AI Assistance**: As a task author, I want to click a button to auto-generate a comprehensive task breakdown and description using AI.
13. **Secure Logout**: As a security-conscious user, I want to securely log out and invalidate my local authentication session.
