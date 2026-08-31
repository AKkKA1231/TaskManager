# TaskMaster — Implementation Plan

> **Project**: TaskMaster - Collaborative Task Tracking & Management Backend  
> **Stack**: Java 17 · Spring Boot 3.3.x · Spring Security 6 · JWT · H2/PostgreSQL · WebSocket · Maven  
> **Total Phases**: 6  
> **Last Updated**: 2026-08-28

---

## Quick Progress Tracker

| Phase | Status | Progress |
|---|---|---|
| **Phase 1** — Project Setup & Foundation | ✅ Complete | 4/4 deliverables |
| **Phase 2** — User Authentication & Security | ✅ Complete | 11/11 deliverables |
| **Phase 3** — Task Management Core | ✅ Complete | 8/8 deliverables |
| **Phase 4** — Team & Project Collaboration | ✅ Complete | 7/7 deliverables |
| **Phase 5** — Comments, Attachments & Notifications | ✅ Complete | 12/12 deliverables |
| **Phase 6** — AI Assistant, Testing & Documentation | ✅ Complete | 9/9 deliverables |

---

## Project Structure (Current State)

```
TaskMasterProject/
├── pom.xml                              ✅
├── problemstatement.md                  ✅
├── implementationPlan.md                ✅
└── src/
    ├── main/
    │   ├── java/com/taskmaster/
    │   │   ├── TaskmasterApplication.java           ✅
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java              ✅
    │   │   │   └── OpenApiConfig.java               ✅
    │   │   ├── controller/
    │   │   │   ├── AuthController.java              ✅
    │   │   │   └── TaskController.java              ✅
    │   │   │   ├── TeamController.java              ❌ TODO Phase 4
    │   │   │   ├── CommentController.java           ❌ TODO Phase 5
    │   │   │   ├── AttachmentController.java        ❌ TODO Phase 5
    │   │   │   ├── NotificationController.java      ❌ TODO Phase 5
    │   │   │   └── AiAssistantController.java       ❌ TODO Phase 6
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java                 ✅
    │   │   │   ├── RegisterRequest.java             ✅
    │   │   │   ├── LoginRequest.java                ✅
    │   │   │   ├── AuthResponse.java                ✅
    │   │   │   ├── UserSummaryResponse.java         ✅
    │   │   │   ├── UserProfileResponse.java         ✅
    │   │   │   ├── UpdateProfileRequest.java        ✅
    │   │   │   ├── CreateTaskRequest.java           ✅
    │   │   │   ├── UpdateTaskRequest.java           ✅
    │   │   │   ├── PatchTaskStatusRequest.java      ✅
    │   │   │   ├── TaskSearchCriteria.java          ✅
    │   │   │   ├── TaskResponse.java                ✅
    │   │   │   ├── CreateTeamRequest.java           ✅
    │   │   │   ├── AddTeamMemberRequest.java        ✅
    │   │   │   ├── TeamResponse.java                ✅
    │   │   │   ├── TeamMemberResponse.java          ✅
    │   │   │   ├── CreateCommentRequest.java        ✅
    │   │   │   ├── CommentResponse.java             ✅
    │   │   │   ├── AttachmentResponse.java          ✅
    │   │   │   ├── NotificationResponse.java        ✅
    │   │   │   ├── AiTaskGenerationRequest.java     ✅
    │   │   │   └── AiTaskGenerationResponse.java    ✅
    │   │   ├── entity/
    │   │   │   ├── User.java                        ✅
    │   │   │   ├── Role.java                        ✅
    │   │   │   ├── Team.java                        ✅
    │   │   │   ├── TeamMember.java                  ✅
    │   │   │   ├── TeamRole.java                    ✅
    │   │   │   ├── Task.java                        ✅
    │   │   │   ├── TaskStatus.java                  ✅
    │   │   │   ├── TaskPriority.java                ✅
    │   │   │   ├── Comment.java                     ✅
    │   │   │   ├── Attachment.java                  ✅
    │   │   │   ├── Notification.java                ✅
    │   │   │   └── NotificationType.java            ✅
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java      ✅
    │   │   │   ├── ResourceNotFoundException.java   ✅
    │   │   │   ├── BadRequestException.java         ✅
    │   │   │   ├── UnauthorizedAccessException.java ✅
    │   │   │   └── FileStorageException.java        ✅
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java              ✅
    │   │   │   ├── TeamRepository.java              ✅
    │   │   │   ├── TeamMemberRepository.java        ✅
    │   │   │   ├── TaskRepository.java              ✅
    │   │   │   ├── CommentRepository.java           ✅
    │   │   │   ├── AttachmentRepository.java        ✅
    │   │   │   └── NotificationRepository.java      ✅
    │   │   ├── security/
    │   │   │   ├── UserPrincipal.java               ✅
    │   │   │   ├── CustomUserDetailsService.java    ✅
    │   │   │   ├── JwtTokenProvider.java            ✅
    │   │   │   ├── JwtAuthenticationFilter.java     ✅
    │   │   │   └── JwtAuthenticationEntryPoint.java ✅
    │   │   └── service/
    │   │       ├── AuthService.java                 ✅
    │   │       ├── TaskSpecification.java           ✅
    │   │       ├── TaskService.java                 ✅
    │   │       ├── TeamService.java                 ❌ TODO Phase 4
    │   │       ├── FileStorageService.java          ❌ TODO Phase 5
    │   │       ├── CommentService.java              ❌ TODO Phase 5
    │   │       ├── AttachmentService.java           ❌ TODO Phase 5
    │   │       ├── NotificationService.java         ❌ TODO Phase 5
    │   │       └── AiAssistantService.java          ❌ TODO Phase 6
    │   └── resources/
    │       └── application.yml                      ✅
    └── test/
        └── java/com/taskmaster/service/
            ├── AuthServiceTest.java                 ✅
            └── TaskServiceTest.java                 ✅
```

---

## Phase 1 — Project Setup & Foundation ✅ COMPLETE

**Goal**: Establish the project skeleton with all dependencies, configuration, and entry point.

### 1.1 Maven Project (pom.xml)

| Dependency | Version | Purpose |
|---|---|---|
| `spring-boot-starter-parent` | 3.3.2 | BOM & build management |
| `spring-boot-starter-web` | - | REST API & HTTP handling |
| `spring-boot-starter-data-jpa` | - | ORM & JPA repositories |
| `spring-boot-starter-security` | - | Authentication & authorization |
| `spring-boot-starter-validation` | - | Bean validation (`@Valid`) |
| `spring-boot-starter-websocket` | - | Real-time WebSocket/STOMP |
| `h2` | runtime | In-memory DB for dev/test |
| `jjwt-api/impl/jackson` | 0.12.5 | JWT token generation & validation |
| `springdoc-openapi-starter-webmvc-ui` | 2.5.0 | OpenAPI 3 / Swagger UI |
| `spring-boot-starter-test` | - | JUnit 5 + MockMvc |
| `spring-security-test` | - | Security-aware test utilities |

### 1.2 Configuration (application.yml)
- H2 in-memory datasource, console at `/h2-console`
- JWT secret key & 24h expiration
- File upload directory `./uploads`, max size 10MB
- Swagger UI at `/swagger-ui.html`
- Server on port `8080`

### 1.3 Deliverables
- [x] [`pom.xml`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/pom.xml)
- [x] [`application.yml`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/resources/application.yml)
- [x] [`TaskmasterApplication.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/TaskmasterApplication.java) — Spring Boot entry point
- [x] Entity enums: `Role`, `TeamRole`, `TaskStatus`, `TaskPriority`, `NotificationType`

---

## Phase 2 — User Authentication & Security ✅ COMPLETE

**Goal**: Stateless JWT authentication, BCrypt password hashing, user registration/login, profile management, Spring Security 6 filter chain.

### 2.1 Security Architecture

```
Request → JwtAuthenticationFilter → [validate Bearer token]
        → CustomUserDetailsService → [load UserPrincipal]
        → SecurityContextHolder → [set Authentication]
        → Controller → [resolve @AuthenticationPrincipal UserPrincipal]
```

### 2.2 Security Classes

| Class | Purpose |
|---|---|
| `UserPrincipal` | Implements `UserDetails`, wraps User entity |
| `CustomUserDetailsService` | Loads user by username/email or ID |
| `JwtTokenProvider` | Generates & validates JWT via jjwt 0.12.x |
| `JwtAuthenticationFilter` | Parses `Authorization: Bearer <token>` |
| `JwtAuthenticationEntryPoint` | Returns clean `401` JSON on auth failure |
| `SecurityConfig` | HttpSecurity, CORS, CSRF-off, route permit list |
| `OpenApiConfig` | Swagger `bearerAuth` JWT security scheme |

### 2.3 Public Routes (no token)
```
POST /api/v1/auth/register
POST /api/v1/auth/login
GET  /swagger-ui/**
GET  /v3/api-docs/**
GET  /h2-console/**
GET  /api/v1/notifications/subscribe/**   (SSE)
GET  /ws/**                               (WebSocket)
```

### 2.4 Auth Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/api/v1/auth/register` | Register — validates uniqueness, BCrypt hash, persist |
| POST | `/api/v1/auth/login` | Login — authenticate, issue JWT |
| GET | `/api/v1/auth/me` | Get current user profile + task stats |
| PUT | `/api/v1/auth/profile` | Update fullName, bio, avatarUrl |
| POST | `/api/v1/auth/logout` | Stateless logout confirmation |

### 2.5 Deliverables
- [x] [`User.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/User.java) entity
- [x] [`Role.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Role.java) enum
- [x] [`UserPrincipal.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/security/UserPrincipal.java)
- [x] [`CustomUserDetailsService.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/security/CustomUserDetailsService.java)
- [x] [`JwtTokenProvider.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/security/JwtTokenProvider.java)
- [x] [`JwtAuthenticationFilter.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/security/JwtAuthenticationFilter.java)
- [x] [`JwtAuthenticationEntryPoint.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/security/JwtAuthenticationEntryPoint.java)
- [x] [`SecurityConfig.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/config/SecurityConfig.java)
- [x] [`OpenApiConfig.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/config/OpenApiConfig.java)
- [x] [`AuthService.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/service/AuthService.java)
- [x] [`AuthController.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/controller/AuthController.java)
- [x] [`AuthServiceTest.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/test/java/com/taskmaster/service/AuthServiceTest.java) — 4 unit tests

---

## Phase 3 — Task Management Core ✅ COMPLETE

**Goal**: Full CRUD for tasks with dynamic search, filtering, sorting, pagination via JPA Specifications.

### 3.1 Task Entity Fields

| Field | Type | Notes |
|---|---|---|
| `id` | Long | PK, auto-generated |
| `title` | String | NOT NULL, max 200 chars |
| `description` | TEXT | Nullable |
| `dueDate` | LocalDateTime | Nullable, ISO-8601 |
| `status` | Enum `TaskStatus` | Default `OPEN` |
| `priority` | Enum `TaskPriority` | Default `MEDIUM` |
| `category` | String | Nullable, max 50 chars |
| `creator` | `@ManyToOne User` | NOT NULL |
| `assignee` | `@ManyToOne User` | Nullable |
| `team` | `@ManyToOne Team` | Nullable |
| `createdAt` / `updatedAt` | LocalDateTime | `@PrePersist` / `@PreUpdate` |

### 3.2 Enums
- **`TaskStatus`**: `OPEN`, `IN_PROGRESS`, `UNDER_REVIEW`, `COMPLETED`, `CANCELLED`
- **`TaskPriority`**: `LOW`, `MEDIUM`, `HIGH`, `URGENT`

### 3.3 Search & Filter Parameters

```
GET /api/v1/tasks?
  query      = keyword search in title/description (LIKE %query%)
  status     = OPEN | IN_PROGRESS | UNDER_REVIEW | COMPLETED | CANCELLED
  priority   = LOW | MEDIUM | HIGH | URGENT
  assigneeId = user ID (exact match)
  teamId     = team ID (exact match)
  dueBefore  = ISO datetime (e.g. 2025-12-31T23:59:59)
  dueAfter   = ISO datetime
  page       = 0-based (default: 0)
  size       = records per page (default: 10)
  sortBy     = field name (default: createdAt)
  sortDir    = asc | desc (default: desc)
```

### 3.4 Authorization Rules

| Action | Who can perform |
|---|---|
| Create task | Any authenticated user |
| View task | Any authenticated user |
| Update task (PUT) | Creator or `ROLE_ADMIN` |
| Patch status (PATCH) | Creator, assignee, or team member |
| Delete task | Creator or `ROLE_ADMIN` |

### 3.5 Task Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/api/v1/tasks` | Create new task |
| GET | `/api/v1/tasks` | Search/list with filters + pagination |
| GET | `/api/v1/tasks/my-tasks` | Tasks assigned to current user |
| GET | `/api/v1/tasks/team/{teamId}` | All tasks for a team |
| GET | `/api/v1/tasks/{id}` | Get task by ID |
| PUT | `/api/v1/tasks/{id}` | Full update (creator/admin) |
| PATCH | `/api/v1/tasks/{id}/status` | Status-only update |
| DELETE | `/api/v1/tasks/{id}` | Delete (creator/admin) |

### 3.6 Deliverables
- [x] [`Task.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Task.java) entity
- [x] [`TaskStatus.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/TaskStatus.java) + [`TaskPriority.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/TaskPriority.java) enums
- [x] Task DTOs — `CreateTaskRequest`, `UpdateTaskRequest`, `PatchTaskStatusRequest`, `TaskSearchCriteria`, `TaskResponse`
- [x] [`TaskRepository.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/repository/TaskRepository.java) with `JpaSpecificationExecutor`
- [x] [`TaskSpecification.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/service/TaskSpecification.java) — dynamic JPA Criteria predicates
- [x] [`TaskService.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/service/TaskService.java) — CRUD + search + auth checks
- [x] [`TaskController.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/controller/TaskController.java) — 8 endpoints
- [x] [`TaskServiceTest.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/test/java/com/taskmaster/service/TaskServiceTest.java) — 15 unit tests across 5 nested groups

---

## Phase 4 — Team & Project Collaboration 🟡 IN PROGRESS

**Goal**: Allow users to create teams, manage membership with roles, and scope tasks to teams.

### 4.1 Team Entity Fields

| Field | Type | Notes |
|---|---|---|
| `id` | Long | PK |
| `name` | String | NOT NULL, max 100 chars |
| `description` | TEXT | Nullable |
| `owner` | `@ManyToOne User` | NOT NULL |
| `createdAt` | LocalDateTime | Auto |

### 4.2 TeamMember Entity Fields

| Field | Type | Notes |
|---|---|---|
| `id` | Long | PK |
| `team` | `@ManyToOne Team` | NOT NULL |
| `user` | `@ManyToOne User` | NOT NULL |
| `role` | Enum `TeamRole` | `OWNER`, `ADMIN`, `MEMBER` |
| `joinedAt` | LocalDateTime | Auto |

> Unique constraint: `(team_id, user_id)` — prevents duplicate membership.

### 4.3 Team DTOs

| DTO | Key Fields |
|---|---|
| `CreateTeamRequest` | `name*`, `description` |
| `AddTeamMemberRequest` | `usernameOrEmail*`, `role` (default: MEMBER) |
| `TeamResponse` | `id`, `name`, `description`, `owner`, `members[]`, `createdAt` |
| `TeamMemberResponse` | `id`, `user` (UserSummaryResponse), `role`, `joinedAt` |

### 4.4 Authorization Rules

| Action | Who can perform |
|---|---|
| Create team | Any authenticated user |
| View team | Any team member |
| Add member | Team `OWNER` or `ADMIN` |
| Remove member | Team `OWNER` or `ADMIN` (cannot remove OWNER) |
| List my teams | Any authenticated user |

### 4.5 Team Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/api/v1/teams` | Create new team |
| GET | `/api/v1/teams` | List teams current user belongs to |
| GET | `/api/v1/teams/{id}` | Get team details + all members |
| POST | `/api/v1/teams/{id}/members` | Add member (OWNER/ADMIN only) |
| GET | `/api/v1/teams/{id}/members` | List all team members |
| DELETE | `/api/v1/teams/{id}/members/{userId}` | Remove member (OWNER/ADMIN only) |

### 4.6 Deliverables
- [x] [`Team.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Team.java) entity
- [x] [`TeamMember.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/TeamMember.java) entity
- [x] [`TeamRole.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/TeamRole.java) enum
- [x] Team DTOs — `CreateTeamRequest`, `AddTeamMemberRequest`, `TeamResponse`, `TeamMemberResponse`
- [x] [`TeamRepository.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/repository/TeamRepository.java) + [`TeamMemberRepository.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/repository/TeamMemberRepository.java)
- [ ] `TeamService.java` — business logic, role-based authorization ❌
- [ ] `TeamController.java` — 6 REST endpoints ❌

---

## Phase 5 — Comments, Attachments & Real-Time Notifications 🔴 NOT STARTED

**Goal**: Enable collaboration through task comments, file attachments, and live notifications via WebSocket and SSE.

### 5.1 Comment Entity Fields

| Field | Notes |
|---|---|
| `id` | PK |
| `content` | TEXT, NOT NULL |
| `task` | `@ManyToOne Task`, NOT NULL |
| `author` | `@ManyToOne User`, NOT NULL |
| `createdAt` / `updatedAt` | Auto-managed |

### 5.2 Attachment Entity Fields

| Field | Notes |
|---|---|
| `id` | PK |
| `fileName`, `fileType` | String — original name & MIME type |
| `fileSize` | Long — bytes |
| `filePath` | String — disk storage path |
| `task` | `@ManyToOne Task`, NOT NULL |
| `uploadedBy` | `@ManyToOne User`, NOT NULL |
| `uploadedAt` | Auto |

### 5.3 Notification Entity Fields

| Field | Notes |
|---|---|
| `id` | PK |
| `recipient` | `@ManyToOne User` |
| `title`, `message` | String |
| `type` | Enum: `TASK_ASSIGNED`, `TASK_UPDATED`, `COMMENT_ADDED`, `TEAM_INVITE` |
| `referenceId` | Long — e.g. taskId |
| `isRead` | Boolean, default `false` |
| `createdAt` | Auto |

### 5.4 Notification Triggers

| Event | Fires when |
|---|---|
| `TASK_ASSIGNED` | Task created/updated with an assignee |
| `TASK_UPDATED` | PUT/PATCH called on any task |
| `COMMENT_ADDED` | New comment posted on a task |

### 5.5 Endpoints

#### Comment Endpoints
| Method | URL | Description |
|---|---|---|
| POST | `/api/v1/tasks/{taskId}/comments` | Add comment to task |
| GET | `/api/v1/tasks/{taskId}/comments` | List all comments for task |
| PUT | `/api/v1/comments/{id}` | Edit comment (author only) |
| DELETE | `/api/v1/comments/{id}` | Delete comment (author or admin) |

#### Attachment Endpoints
| Method | URL | Description |
|---|---|---|
| POST | `/api/v1/tasks/{taskId}/attachments` | Upload file (`multipart/form-data`) |
| GET | `/api/v1/tasks/{taskId}/attachments` | List task attachments |
| GET | `/api/v1/attachments/{id}/download` | Stream file download |

#### Notification Endpoints
| Method | URL | Description |
|---|---|---|
| GET | `/api/v1/notifications` | Get all notifications for current user |
| PATCH | `/api/v1/notifications/{id}/read` | Mark one as read |
| PATCH | `/api/v1/notifications/read-all` | Mark all as read |
| GET | `/api/v1/notifications/subscribe` | SSE stream subscription |

### 5.6 Deliverables
- [x] [`Comment.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Comment.java) entity
- [x] [`Attachment.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Attachment.java) entity
- [x] [`Notification.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/Notification.java) entity
- [x] [`NotificationType.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/entity/NotificationType.java) enum
- [x] All DTOs — `CreateCommentRequest`, `CommentResponse`, `AttachmentResponse`, `NotificationResponse`
- [x] Repositories — `CommentRepository`, `AttachmentRepository`, `NotificationRepository`
- [ ] `WebSocketConfig.java` — STOMP broker setup ❌
- [ ] `FileStorageService.java` — upload/download/storage ❌
- [ ] `CommentService.java` ❌
- [ ] `AttachmentService.java` ❌
- [ ] `NotificationService.java` — WebSocket + SSE push ❌
- [ ] `CommentController.java` ❌
- [ ] `AttachmentController.java` ❌
- [ ] `NotificationController.java` ❌

---

## Phase 6 — AI Assistant, Testing & Documentation 🔴 NOT STARTED

**Goal**: AI task description generation, integration tests, data seeder, and README.

### 6.1 AI Task Generator

**Endpoint**: `POST /api/v1/ai/generate-task`

**Strategy** (graceful degradation):
1. If `OPENAI_API_KEY` env var is configured → call OpenAI REST API (`gpt-3.5-turbo`)
2. If offline/unconfigured → built-in heuristic generator produces rich structured output from keyword analysis

**Response includes**:
- `generatedTitle` — cleaned & normalized task title
- `generatedDescription` — full structured description
- `suggestedPriority` — LOW / MEDIUM / HIGH / URGENT
- `acceptanceCriteria` — list of testable AC items
- `suggestedTags` — relevant keyword labels

### 6.2 Data Seeder
`DataSeeder` (`ApplicationRunner`) seeds demo data on startup (dev profile):
- 2 users: `admin@taskmaster.com` / `user@taskmaster.com`
- 1 team with both users as members
- 4 tasks in various statuses and priorities

### 6.3 Integration Tests

| Test Class | Coverage |
|---|---|
| `AuthControllerTest` | Register/login flow, duplicate validation, 400/401 errors |
| `TaskControllerTest` | Full CRUD with JWT headers, filter params, pagination |
| `TeamControllerTest` | Team creation, member add/remove, role authorization |

### 6.4 README Sections
1. Project overview & feature list
2. Technology stack table
3. Prerequisites (Java 17, Maven 3.8+)
4. Quick start — `mvn spring-boot:run`
5. API documentation link + auth flow walkthrough
6. Sample curl requests for all major operations
7. Project structure tree
8. Environment variables table
9. Contributing guidelines

### 6.5 Deliverables
- [x] [`AiTaskGenerationRequest.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/dto/AiTaskGenerationRequest.java) DTO
- [x] [`AiTaskGenerationResponse.java`](file:///c:/LOCAL_DISK_%28D%29/TaskMasterProject/src/main/java/com/taskmaster/dto/AiTaskGenerationResponse.java) DTO
- [ ] `AiAssistantService.java` — OpenAI + heuristic fallback ❌
- [ ] `AiAssistantController.java` ❌
- [ ] `WebSocketConfig.java` (shared with Phase 5) ❌
- [ ] `DataSeeder.java` ❌
- [ ] `AuthControllerTest.java` — MockMvc integration tests ❌
- [ ] `TaskControllerTest.java` — MockMvc integration tests ❌
- [ ] `README.md` ❌

---

## Full REST API Reference

```
═══════════════════════════════════════════════════════════════
  AUTHENTICATION
═══════════════════════════════════════════════════════════════
  POST   /api/v1/auth/register                  ✅ LIVE
  POST   /api/v1/auth/login                     ✅ LIVE
  GET    /api/v1/auth/me                        ✅ LIVE
  PUT    /api/v1/auth/profile                   ✅ LIVE
  POST   /api/v1/auth/logout                    ✅ LIVE

═══════════════════════════════════════════════════════════════
  TASKS
═══════════════════════════════════════════════════════════════
  POST   /api/v1/tasks                          ✅ LIVE
  GET    /api/v1/tasks  ?query &status &priority
                        &assigneeId &teamId
                        &dueBefore &dueAfter
                        &page &size &sortBy &sortDir  ✅ LIVE
  GET    /api/v1/tasks/my-tasks                 ✅ LIVE
  GET    /api/v1/tasks/team/{teamId}            ✅ LIVE
  GET    /api/v1/tasks/{id}                     ✅ LIVE
  PUT    /api/v1/tasks/{id}                     ✅ LIVE
  PATCH  /api/v1/tasks/{id}/status              ✅ LIVE
  DELETE /api/v1/tasks/{id}                     ✅ LIVE

═══════════════════════════════════════════════════════════════
  TEAMS
═══════════════════════════════════════════════════════════════
  POST   /api/v1/teams                          ❌ Phase 4
  GET    /api/v1/teams                          ❌ Phase 4
  GET    /api/v1/teams/{id}                     ❌ Phase 4
  POST   /api/v1/teams/{id}/members             ❌ Phase 4
  GET    /api/v1/teams/{id}/members             ❌ Phase 4
  DELETE /api/v1/teams/{id}/members/{userId}    ❌ Phase 4

═══════════════════════════════════════════════════════════════
  COMMENTS
═══════════════════════════════════════════════════════════════
  POST   /api/v1/tasks/{taskId}/comments        ❌ Phase 5
  GET    /api/v1/tasks/{taskId}/comments        ❌ Phase 5
  PUT    /api/v1/comments/{id}                  ❌ Phase 5
  DELETE /api/v1/comments/{id}                  ❌ Phase 5

═══════════════════════════════════════════════════════════════
  ATTACHMENTS
═══════════════════════════════════════════════════════════════
  POST   /api/v1/tasks/{taskId}/attachments     ❌ Phase 5
  GET    /api/v1/tasks/{taskId}/attachments     ❌ Phase 5
  GET    /api/v1/attachments/{id}/download      ❌ Phase 5

═══════════════════════════════════════════════════════════════
  NOTIFICATIONS
═══════════════════════════════════════════════════════════════
  GET    /api/v1/notifications                  ❌ Phase 5
  PATCH  /api/v1/notifications/{id}/read        ❌ Phase 5
  PATCH  /api/v1/notifications/read-all         ❌ Phase 5
  GET    /api/v1/notifications/subscribe        ❌ Phase 5 (SSE)

═══════════════════════════════════════════════════════════════
  AI ASSISTANT
═══════════════════════════════════════════════════════════════
  POST   /api/v1/ai/generate-task               ❌ Phase 6

═══════════════════════════════════════════════════════════════
  INFRASTRUCTURE
═══════════════════════════════════════════════════════════════
  GET    /swagger-ui.html                       ✅ LIVE
  GET    /v3/api-docs                           ✅ LIVE
  GET    /h2-console                            ✅ LIVE
  WS     /ws                                    ❌ Phase 5 (STOMP)
```

---

## Next Actions

| Priority | Task |
|---|---|
| 🔴 Next | Implement `TeamService.java` + `TeamController.java` (Phase 4) |
| 🟠 Then | `WebSocketConfig` + `FileStorageService` + Comment/Attachment/Notification services (Phase 5) |
| 🟡 Then | `AiAssistantService` + Integration tests + `README.md` (Phase 6) |
