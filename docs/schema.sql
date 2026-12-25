-- SkillPath MySQL Database Schema (MySQL 8.0+)
-- Normalized relational schema covering all 5 modules

CREATE DATABASE IF NOT EXISTS skillpath_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE skillpath_db;

-- 1. Users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ROLE_USER',
    target_role VARCHAR(120),
    bio TEXT,
    github_url VARCHAR(255),
    linkedin_url VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- 2. Learning Paths
CREATE TABLE IF NOT EXISTS learning_paths (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    difficulty_level VARCHAR(40) NOT NULL DEFAULT 'BEGINNER_TO_ADVANCED',
    estimated_weeks INT NOT NULL DEFAULT 12,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. Learning Stages
CREATE TABLE IF NOT EXISTS learning_stages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learning_path_id BIGINT NOT NULL,
    stage_order INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    estimated_hours INT NOT NULL DEFAULT 10,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_stage_path FOREIGN KEY (learning_path_id) REFERENCES learning_paths(id) ON DELETE CASCADE,
    UNIQUE KEY uk_path_stage_order (learning_path_id, stage_order)
) ENGINE=InnoDB;

-- 4. Learning Topics
CREATE TABLE IF NOT EXISTS learning_topics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learning_stage_id BIGINT NOT NULL,
    topic_order INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    estimated_hours INT NOT NULL DEFAULT 3,
    resource_summary TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_topic_stage FOREIGN KEY (learning_stage_id) REFERENCES learning_stages(id) ON DELETE CASCADE,
    UNIQUE KEY uk_stage_topic_order (learning_stage_id, topic_order)
) ENGINE=InnoDB;

-- 5. Topic Prerequisites (Self-referential M:N)
CREATE TABLE IF NOT EXISTS topic_prerequisites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    topic_id BIGINT NOT NULL,
    prerequisite_topic_id BIGINT NOT NULL,
    CONSTRAINT fk_prereq_topic FOREIGN KEY (topic_id) REFERENCES learning_topics(id) ON DELETE CASCADE,
    CONSTRAINT fk_prereq_required FOREIGN KEY (prerequisite_topic_id) REFERENCES learning_topics(id) ON DELETE CASCADE,
    UNIQUE KEY uk_topic_prereq (topic_id, prerequisite_topic_id)
) ENGINE=InnoDB;

-- 6. User Learning Paths (Enrollment & Active Path)
CREATE TABLE IF NOT EXISTS user_learning_paths (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    learning_path_id BIGINT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ulp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ulp_path FOREIGN KEY (learning_path_id) REFERENCES learning_paths(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_path (user_id, learning_path_id)
) ENGINE=InnoDB;

-- 7. User Topic Progress
CREATE TABLE IF NOT EXISTS user_topic_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    status ENUM('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'NOT_STARTED',
    notes TEXT,
    completed_at TIMESTAMP NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_utp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_utp_topic FOREIGN KEY (topic_id) REFERENCES learning_topics(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_topic (user_id, topic_id),
    INDEX idx_utp_user_status (user_id, status)
) ENGINE=InnoDB;

-- 8. Questions
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    technology VARCHAR(80) NOT NULL,
    topic VARCHAR(100) NOT NULL,
    difficulty_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') NOT NULL DEFAULT 'BEGINNER',
    question_text TEXT NOT NULL,
    explanation TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_questions_tech_topic (technology, topic)
) ENGINE=InnoDB;

-- 9. Question Options
CREATE TABLE IF NOT EXISTS question_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    option_label CHAR(1) NOT NULL,
    option_text VARCHAR(500) NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 10. Assessment Attempts
CREATE TABLE IF NOT EXISTS assessment_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    technology VARCHAR(80) NOT NULL,
    topic VARCHAR(100) NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    score_percentage DECIMAL(5,2) NOT NULL,
    performance_level VARCHAR(40) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_attempt_user_topic (user_id, technology, topic)
) ENGINE=InnoDB;

-- 11. Assessment Answers
CREATE TABLE IF NOT EXISTS assessment_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_ans_attempt FOREIGN KEY (attempt_id) REFERENCES assessment_attempts(id) ON DELETE CASCADE,
    CONSTRAINT fk_ans_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    CONSTRAINT fk_ans_option FOREIGN KEY (selected_option_id) REFERENCES question_options(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 12. Projects
CREATE TABLE IF NOT EXISTS projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    features TEXT,
    status ENUM('PLANNING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PLANNING',
    github_url VARCHAR(300),
    live_url VARCHAR(300),
    start_date DATE,
    completion_date DATE,
    can_explain_independently ENUM('YES', 'PARTIALLY', 'NEED_TO_LEARN_MORE') NOT NULL DEFAULT 'PARTIALLY',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_project_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_projects_user_status (user_id, status)
) ENGINE=InnoDB;

-- 13. Project Technologies
CREATE TABLE IF NOT EXISTS project_technologies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    technology_name VARCHAR(80) NOT NULL,
    CONSTRAINT fk_pt_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 14. Project Knowledge Checklists
CREATE TABLE IF NOT EXISTS project_knowledge_checklists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL UNIQUE,
    understands_architecture BOOLEAN NOT NULL DEFAULT FALSE,
    understands_frontend BOOLEAN NOT NULL DEFAULT FALSE,
    understands_backend BOOLEAN NOT NULL DEFAULT FALSE,
    understands_database BOOLEAN NOT NULL DEFAULT FALSE,
    understands_api BOOLEAN NOT NULL DEFAULT FALSE,
    understands_auth BOOLEAN NOT NULL DEFAULT FALSE,
    understands_error_handling BOOLEAN NOT NULL DEFAULT FALSE,
    understands_deployment BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pkc_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 15. Job Applications
CREATE TABLE IF NOT EXISTS job_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    job_role VARCHAR(150) NOT NULL,
    job_description TEXT,
    job_location VARCHAR(120),
    job_type VARCHAR(60),
    required_skills VARCHAR(500),
    application_date DATE NOT NULL,
    application_link VARCHAR(300),
    recruiter_contact VARCHAR(150),
    notes TEXT,
    interview_date DATE,
    follow_up_date DATE,
    status ENUM('INTERESTED', 'APPLIED', 'ASSESSMENT', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED', 'ON_HOLD') NOT NULL DEFAULT 'APPLIED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_jobs_user_status (user_id, status),
    INDEX idx_jobs_user_date (user_id, application_date)
) ENGINE=InnoDB;

-- 16. Interview Records
CREATE TABLE IF NOT EXISTS interview_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_application_id BIGINT NOT NULL,
    round_name VARCHAR(120) NOT NULL,
    interview_date DATE NOT NULL,
    questions_asked TEXT,
    experience_notes TEXT,
    outcome VARCHAR(80),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ir_job FOREIGN KEY (job_application_id) REFERENCES job_applications(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 17. Learning Activity Logs
CREATE TABLE IF NOT EXISTS learning_activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_type VARCHAR(60) NOT NULL,
    description VARCHAR(255) NOT NULL,
    activity_date DATE NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 30,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lal_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_lal_user_date (user_id, activity_date)
) ENGINE=InnoDB;
