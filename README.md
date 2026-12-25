# SkillPath — Full-Stack Learning & Career Management Platform

SkillPath helps students, fresh graduates, and self-taught programmers organize their entire learning-to-job journey in one place:

1. **Personalized Learning Roadmap**: Java Full Stack, Python Developer, Machine Learning Engineer, and Generative AI Developer paths with prerequisite enforcement and persistent MySQL progress.
2. **Skill Assessment System**: Topic-wise MCQs (Java, Python, Machine Learning) with instant grading, explanations, performance classification, and weak-topic recommendations.
3. **Project Builder & Portfolio Tracker**: CRUD projects, technical understanding checklist, self-assessment, and completed portfolio view.
4. **Job Application Tracker**: Track applications, statuses, search/filter/sort, interview rounds, and upcoming interviews.
5. **Progress Analytics Dashboard**: Real-time Recharts visualizations backed by MySQL data.

---

## Project Structure

```
skillpath/
├── backend/                  # Spring Boot 3 (Java 17, Maven, Spring Security + JWT, JPA/Hibernate)
├── frontend/                 # React 18 + Vite + React Router + Axios + Recharts
└── docs/
    ├── schema.sql            # Normalized 17-table MySQL 8.0+ schema
    └── ARCHITECTURE_AND_API_GUIDE.md
```

---

## Prerequisites & Local Setup

### 1. MySQL Setup
1. Ensure MySQL Server 8.0+ is running.
2. (Optional) Open MySQL Workbench and run `docs/schema.sql` to inspect/create `skillpath_db`. Spring Boot also auto-creates/updates tables and seeds all 4 learning roadmaps + MCQ question bank on first startup.

### 2. Backend Setup (Spring Tool Suite / Maven)
1. Copy `backend/.env.example` to `backend/.env` (or set environment variables `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`).
2. **In Spring Tool Suite (STS)**:
   - `File` -> `Import...` -> `Maven` -> `Existing Maven Projects` -> select `skillpath/backend`.
   - Right-click project -> `Run As` -> `Spring Boot App`.
3. **Or via Terminal** (if standalone Maven `mvn` is installed on PATH):
   ```powershell
   cd backend
   mvn spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

### 3. Frontend Setup (VS Code / Node.js)
1. Copy `frontend/.env.example` to `frontend/.env`.
2. Install dependencies and start the dev server:
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```
   The React app starts on `http://localhost:5173`.

---

## Running Tests

- **Backend tests** (uses H2 in-memory MySQL-mode database, no MySQL required):
  `cd backend && mvn test` (or `Run As -> JUnit Test` in STS)
- **Frontend tests**:
  `cd frontend && npm test`
