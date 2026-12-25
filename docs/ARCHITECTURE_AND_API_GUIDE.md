# SkillPath Architecture & Beginner's Full-Stack Guide

## 1. How Frontend, Backend, REST APIs, Database & Auth Work Together

1. **React Frontend (`frontend/src/`)**:
   - Displays UI pages (`DashboardPage`, `RoadmapPage`, `AssessmentPage`, `ProjectsPage`, `JobsPage`).
   - Uses **Axios** (`src/api/apiClient.js`) to send HTTP requests (`GET`, `POST`, `PUT`, `DELETE`) with JSON payloads to `http://localhost:8080/api/...`.
2. **JWT Authentication Flow**:
   - When you register (`POST /api/auth/register`) or log in (`POST /api/auth/login`), Spring Boot hashes/verifies your password using **BCrypt** and returns a signed **JWT token**.
   - React stores the token and Axios automatically attaches `Authorization: Bearer <token>` on every API request.
   - On the backend, `JwtAuthenticationFilter` validates the token and sets the authenticated user in `SecurityContextHolder`.
   - Every service uses `CurrentUserProvider.getCurrentUser()` so users can **never** access or modify another user's data.
3. **Spring Boot Layered Architecture (`backend/src/main/java/com/skillpath/`)**:
   - `controller/`: Receives HTTP requests, validates input (`@Valid`), calls services, returns JSON + HTTP status codes.
   - `service/`: Business rules (prerequisite checks, MCQ scoring, ownership checks, analytics aggregation).
   - `repository/`: Spring Data JPA interfaces that generate SQL queries against MySQL.
   - `entity/`: Java classes mapped to MySQL tables via Hibernate (`@Entity`, `@Table`, `@ManyToOne`, `@OneToMany`).
   - `dto/`: Java `record` classes defining clean JSON request/response shapes without exposing sensitive fields like `passwordHash`.
   - `exception/`: `GlobalExceptionHandler` (`@RestControllerAdvice`) turns exceptions into clean JSON error responses.

---

## 2. REST API Reference (for Postman)

### Authentication (Public)
- `POST /api/auth/register` — `{ fullName, email, password, targetRole }`
- `POST /api/auth/login` — `{ email, password }`

### Profile (Requires `Authorization: Bearer <token>`)
- `GET /api/profile`
- `PUT /api/profile`

### Learning Roadmap
- `GET /api/learning-paths` — List all 4 paths with your completion %
- `GET /api/learning-paths/{id}` — Full stages, topics, prerequisites, and progress
- `POST /api/learning-paths/{id}/enroll` — Enroll or switch active path
- `PUT /api/topics/{id}/progress` — `{ status: "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED", notes }`

### Skill Assessment
- `GET /api/assessments` — Available technologies and topics
- `GET /api/assessments/questions?technology=Java&topic=OOP` — Fetch MCQs
- `POST /api/assessments/submit` — Submit answers, get score + explanations
- `GET /api/assessments/history` — Past attempts
- `GET /api/assessments/weak-topics` — Topics averaging below 70%

### Projects & Portfolio
- `GET /api/projects` (optional `?status=COMPLETED`)
- `POST /api/projects`
- `PUT /api/projects/{id}`
- `DELETE /api/projects/{id}`

### Job Applications
- `GET /api/jobs` (optional `?search=...&status=APPLIED&sortDir=desc`)
- `GET /api/jobs/stats`
- `POST /api/jobs`
- `PUT /api/jobs/{id}`
- `DELETE /api/jobs/{id}`
- `POST /api/jobs/{id}/interviews`

### Analytics Dashboard
- `GET /api/analytics/dashboard` — Aggregated learning, assessment, project, job, and weekly activity data
