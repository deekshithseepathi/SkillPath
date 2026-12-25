# SkillPath – Learning & Career Companion

SkillPath is a full-stack web application designed to help students and fresh graduates manage their technical learning, projects, and job applications in one place.

The platform brings learning roadmaps, skill assessments, project tracking, and job application management together in a single dashboard.

## Features

### 1. Dashboard
- Overview of learning and career progress.
- Visual progress analytics.

### 2. Learning Roadmap
- Explore structured learning paths.
- Track learning progress and completed topics.

### 3. Skill Assessment
- Topic-based multiple-choice assessments.
- Instant evaluation and performance feedback.
- Identify topics that need improvement.

### 4. Project Management
- Add, update, and delete projects.
- Track project status.
- Maintain technical knowledge checklists.

### 5. Job Application Tracker
- Record job applications.
- Track application statuses.
- Manage interview rounds and upcoming interviews.

### 6. User Authentication
- User registration and login.
- JWT-based authentication.
- Protected application routes.

## Technologies Used

| Area | Technologies |
|---|---|
| Frontend | React, JavaScript, HTML, CSS |
| Backend | Java, Spring Boot |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| API Communication | REST APIs, Axios |
| Security | Spring Security, JWT |
| Build Tool | Maven |
| Development Tools | STS, VS Code |

## Application Architecture

The application follows a frontend-backend architecture.

1. The user interacts with the React frontend.
2. Axios sends HTTP requests to the Spring Boot backend.
3. Spring Boot REST controllers receive the requests.
4. Service classes handle the application logic.
5. Spring Data JPA communicates with the MySQL database.
6. The backend sends responses to the frontend, which updates the interface.

**Application flow:**

`React Frontend → Axios → REST API → Spring Boot → Spring Data JPA → MySQL`

## Project Structure

```text
SkillPath/
├── backend/
│   ├── src/
│   └── pom.xml
├── frontend/
│   ├── src/
│   └── package.json
├── docs/
│   ├── schema.sql
│   └── ARCHITECTURE_AND_API_GUIDE.md
├── .gitignore
└── README.md
```

## Prerequisites

- Java 17
- Maven
- Node.js and npm
- MySQL Server 8.0+
- STS or another Java IDE
- VS Code or another frontend editor

## Running the Project Locally

### 1. Clone the repository

```bash
git clone https://github.com/deekshithseepathi/SkillPath.git
cd SkillPath
```

### 2. Configure MySQL

- Start MySQL Server.
- Create the database `skillpath_db`, or use the provided `docs/schema.sql`.
- Configure these environment variables before starting the backend:

```text
DB_USERNAME
DB_PASSWORD
JWT_SECRET
```

Use your own database credentials and a strong, randomly generated JWT secret. Never commit actual credentials or secrets.

### 3. Start the Backend

Open a terminal inside the backend folder:

```bash
cd backend
mvn spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 4. Start the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs at:

`http://localhost:5173`

Make sure the frontend API URL is configured according to `frontend/.env.example`.

## Learning Outcomes

This project provided practical exposure to:

- Java and object-oriented programming.
- Spring Boot application structure.
- REST API development.
- Database integration using Spring Data JPA.
- Authentication using JWT.
- Frontend and backend communication.
- React-based user interfaces.
- Full-stack application development.

## Repository

GitHub: https://github.com/deekshithseepathi/SkillPath
