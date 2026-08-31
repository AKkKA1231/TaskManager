# TaskMaster — Collaborative Task Tracking & Management Backend

TaskMaster is a RESTful backend application built with **Java 17**, **Spring Boot 3.3.x**, and **Spring Security 6**. It provides collaborative task management, team workflows, scoped searching, file attachments, real-time notifications, and assisted task metadata generation.

---

## 🚀 Key Features

- **User Authentication & Security**: Stateless JWT authentication (`jjwt 0.12.5`), BCrypt password hashing, and granular role-based access control (`ROLE_ADMIN`, `ROLE_USER`).
- **Task Management Core**: Full CRUD operations for tasks with dynamic searching, filtering, and pagination powered by Spring Data JPA Specifications.
- **Team & Project Collaboration**: Create teams, invite members with roles (`OWNER`, `ADMIN`, `MEMBER`), and scope tasks to team workspaces.
- **Task Comments & Attachments**: Interactive task comments with author authorization checks and file attachment handling with streaming download endpoints.
- **Real-Time Notifications**: Dual-channel notifications pushed via WebSockets (STOMP over SockJS) and Server-Sent Events (SSE).
- **AI Task Assistant**: Intelligent task description, title, priority, tag, and acceptance criteria generator with OpenAI API integration and smart heuristic fallback engine.
- **OpenAPI 3 / Swagger Documentation**: Interactive API documentation generated dynamically at `/swagger-ui.html`.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| **Language & Runtime** | Java 17 |
| **Framework** | Spring Boot 3.3.2 |
| **Security & Auth** | Spring Security 6, JWT (`jjwt 0.12.5`), BCrypt |
| **Persistence & Database** | Spring Data JPA, H2 (development), PostgreSQL + Flyway (production) |
| **Real-Time Communication** | Spring WebSocket (STOMP), Server-Sent Events (SSE) |
| **Documentation** | SpringDoc OpenAPI 3.0 (Swagger UI) |
| **Build & Dependencies** | Apache Maven 3.8+ |
| **Testing** | JUnit 5, Mockito, Spring Security Test, MockMvc |

---

## 📋 Prerequisites & Quick Start

### Prerequisites
- **JDK 17** or higher installed and configured in system PATH.
- Docker Desktop is optional for running the production-like stack.

### Quick Start

1. **Clone the repository**:
   ```bash
   git clone https://github.com/AKkKA1231/TaskManager.git
   cd TaskManager
   ```

2. **Build and test the project**:
   ```bash
   ./mvnw clean test
   ```

3. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Open the TaskMaster web app**:
   Open browser at: `http://localhost:8080`

5. **Access interactive Swagger UI**:
   Open browser at: `http://localhost:8080/swagger-ui.html`

6. **Check service health**:
   `GET http://localhost:8080/actuator/health`

### Production-like startup

Set deployment-only credentials first (use long, random values outside local development):

```bash
export TASKMASTER_DB_PASSWORD="replace-with-a-strong-password"
export TASKMASTER_JWT_SECRET="replace-with-at-least-64-random-characters"
```

On PowerShell, use `$env:TASKMASTER_DB_PASSWORD` and `$env:TASKMASTER_JWT_SECRET`.

```bash
docker compose up --build
```

This starts PostgreSQL and the API with the `prod` profile. Docker Compose refuses to start if either required secret is missing.

---

## 🔑 Demo Seed Accounts

Upon initial startup, `DataSeeder` populates the database with demo accounts:

| Role | Username / Email | Password |
|---|---|---|
| **Admin** | `admin@taskmaster.com` | `admin123` |
| **Developer** | `dev@taskmaster.com` | `password123` |

---

## 🌐 Complete REST API Endpoint Reference

### Authentication (`/api/v1/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Public | Register a new user account |
| `POST` | `/api/v1/auth/login` | Public | Authenticate user & receive JWT Bearer token |
| `GET` | `/api/v1/auth/me` | Authenticated | Get profile details and task stats of current user |
| `PUT` | `/api/v1/auth/profile` | Authenticated | Update user profile fields (fullName, bio, avatarUrl) |
| `POST` | `/api/v1/auth/logout` | Authenticated | Stateless client logout confirmation |

### Tasks (`/api/v1/tasks`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/tasks` | Authenticated | Create a new task |
| `GET` | `/api/v1/tasks` | Authenticated | Search & filter tasks with pagination and sorting |
| `GET` | `/api/v1/tasks/my-tasks` | Authenticated | Get tasks assigned to current user |
| `GET` | `/api/v1/tasks/team/{teamId}` | Team Member | Get all tasks for a specific team |
| `GET` | `/api/v1/tasks/{id}` | Participant/Team Member/Admin | Get task details by ID |
| `PUT` | `/api/v1/tasks/{id}` | Creator/Admin | Full update of task details |
| `PATCH` | `/api/v1/tasks/{id}/status` | Creator/Assignee/Member | Patch task status (`OPEN`, `IN_PROGRESS`, `COMPLETED`, etc.) |
| `DELETE` | `/api/v1/tasks/{id}` | Creator/Admin | Delete task permanently |

### Teams (`/api/v1/teams`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/teams` | Authenticated | Create a new team workspace |
| `GET` | `/api/v1/teams` | Authenticated | List all teams current user belongs to |
| `GET` | `/api/v1/teams/{id}` | Team Member | Get team details and member list |
| `POST` | `/api/v1/teams/{id}/members` | Owner/Admin | Add a new member to the team |
| `GET` | `/api/v1/teams/{id}/members` | Team Member | List all members of a team |
| `DELETE` | `/api/v1/teams/{id}/members/{userId}` | Owner/Admin | Remove a member from the team |

### Comments & Attachments (`/api/v1/`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/tasks/{taskId}/comments` | Task Access | Add a comment to a task |
| `GET` | `/api/v1/tasks/{taskId}/comments` | Task Access | Get comments for a task |
| `PUT` | `/api/v1/comments/{id}` | Comment Author | Edit comment content |
| `DELETE` | `/api/v1/comments/{id}` | Author/Admin | Delete comment |
| `POST` | `/api/v1/tasks/{taskId}/attachments` | Task Access | Upload file attachment |
| `GET` | `/api/v1/tasks/{taskId}/attachments` | Task Access | List attachments for a task |
| `GET` | `/api/v1/attachments/{id}/download` | Task Access | Download file attachment |

### Real-Time Notifications & AI (`/api/v1/`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/notifications` | Authenticated | Get user notifications |
| `PATCH` | `/api/v1/notifications/{id}/read` | Recipient | Mark notification as read |
| `PATCH` | `/api/v1/notifications/read-all` | Recipient | Mark all notifications as read |
| `GET` | `/api/v1/notifications/subscribe` | Authenticated | Subscribe to real-time SSE stream |
| `POST` | `/api/v1/ai/generate-task` | Authenticated | Generate task description and metadata using AI |

---

## 💻 Sample `curl` Usage

### 1. Register & Login
```bash
# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail": "admin@taskmaster.com", "password": "admin123"}'
```

### 2. Create Task
```bash
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Build Spring Security JWT Filter",
    "description": "Configure stateless security filter chain and token parsing",
    "priority": "HIGH",
    "status": "IN_PROGRESS",
    "category": "Security"
  }'
```

### 3. Generate Task Details via AI
```bash
curl -X POST http://localhost:8080/api/v1/ai/generate-task \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Create user authentication API with JWT",
    "context": "Spring Boot 3 REST API backend project"
  }'
```

---

## 📁 Directory Layout

```
TaskMasterProject/
├── pom.xml
├── README.md
├── implementationPlan.md
└── src/
    ├── main/
    │   ├── java/com/taskmaster/
    │   │   ├── TaskmasterApplication.java
    │   │   ├── config/          # Security, OpenAPI, WebSocket, DataSeeder
    │   │   ├── controller/      # REST API Controllers (Auth, Task, Team, Comment, Attachment, Notification, AI)
    │   │   ├── dto/             # Requests & Response DTOs
    │   │   ├── entity/          # JPA Entities (User, Task, Team, Comment, Attachment, Notification)
    │   │   ├── exception/       # Global Exception Handler & Custom Exceptions
    │   │   ├── repository/      # Spring Data Repositories
    │   │   ├── security/        # JWT Provider, Custom UserDetailsService, UserPrincipal
    │   │   └── service/         # Business Logic Services
    │   └── resources/
    │       ├── application.yml
    │       ├── application-prod.yml
    │       └── db/migration/   # Flyway production schema
    └── test/
        └── java/com/taskmaster/
            ├── controller/      # Integration Tests (MockMvc)
            └── service/         # Unit Tests (Mockito)
```

## Architecture and access model

Requests flow through the JWT security filter, then thin REST controllers, transactional application services, and Spring Data repositories. DTOs form the external API boundary so JPA entities are not serialized directly.

Task access is centralized in `TaskAccessPolicy`. A normal user can see a task only when they created it, are assigned to it, or belong to its team. The same rule protects task details, search results, comments, attachments, and file downloads. Administrators can inspect all tasks. Team-owner and team-admin rules remain separate because they govern membership management rather than task participation.

Development uses the default `dev` profile with an in-memory H2 database and sample data. Production uses PostgreSQL, Flyway migrations, environment-supplied secrets, restricted CORS origins, disabled sample data, and Hibernate schema validation.

---

## 📜 License

Distributed under the MIT License. See `LICENSE` for more information.
