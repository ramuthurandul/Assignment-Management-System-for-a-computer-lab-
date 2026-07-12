-- =====================================================================
-- Assignment Management System (AMS) - Full Database Schema (v2)
-- Dialect: MySQL 8+
--
-- This supersedes the earlier ams_database_schema.sql. Changes for the
-- full Java Swing build:
--   - Added `classes` table; students/teachers now reference class_id
--     (Manage Classes screen needs a real table, not a free-text field).
--   - Added `system_logs` (View System Logs / audit trail).
--   - Added `reports` (Generate Reports).
--   - Added `settings` (System Settings, simple key/value store).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS ams_db;
USE ams_db;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- classes  (Manage Classes)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS classes;
CREATE TABLE classes (
    class_id    INT AUTO_INCREMENT PRIMARY KEY,
    class_name  VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- users  (base entity, ISA parent of student/teacher/admin)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,   -- SHA-256 hash, see PasswordUtil
    email       VARCHAR(150) NOT NULL UNIQUE,
    role        ENUM('student','teacher','admin') NOT NULL,
    active      TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- students
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS students;
CREATE TABLE students (
    student_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL UNIQUE,
    class_id    INT NULL,
    CONSTRAINT fk_students_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_students_class FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- teachers
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS teachers;
CREATE TABLE teachers (
    teacher_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL UNIQUE,
    class_id    INT NULL,
    CONSTRAINT fk_teachers_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_teachers_class FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- admins
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS admins;
CREATE TABLE admins (
    admin_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL UNIQUE,
    CONSTRAINT fk_admins_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- subjects
--   Each subject belongs to exactly one grade/class (e.g. "Grade 8
--   Mathematics" is a different row from "Grade 9 Mathematics"). This
--   is what lets us restrict a student to only enrolling in subjects
--   that match their own grade.
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS subjects;
CREATE TABLE subjects (
    subject_id    INT AUTO_INCREMENT PRIMARY KEY,
    class_id      INT NOT NULL,
    subject_name  VARCHAR(100) NOT NULL,
    subject_code  VARCHAR(20)  NOT NULL UNIQUE,
    description   TEXT,
    CONSTRAINT fk_subject_class FOREIGN KEY (class_id) REFERENCES classes(class_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- enrollments  (Student M:N Subject - "Enrolls")
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS enrollments;
CREATE TABLE enrollments (
    enrollment_id  INT AUTO_INCREMENT PRIMARY KEY,
    student_id     INT NOT NULL,
    subject_id     INT NOT NULL,
    enrolled_on    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_subject (student_id, subject_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_enroll_subject FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- teaching_assignments  (Teacher M:N Subject - "teaches")
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS teaching_assignments;
CREATE TABLE teaching_assignments (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    teacher_id   INT NOT NULL,
    subject_id   INT NOT NULL,
    UNIQUE KEY uq_teacher_subject (teacher_id, subject_id),
    CONSTRAINT fk_teaches_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE,
    CONSTRAINT fk_teaches_subject FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- assignments  ("has": Subject 1-N Assignment, "creates": Teacher 1-N Assignment)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS assignments;
CREATE TABLE assignments (
    assignment_id  INT AUTO_INCREMENT PRIMARY KEY,
    subject_id     INT NOT NULL,
    teacher_id     INT NOT NULL,
    title          VARCHAR(150) NOT NULL,
    description    TEXT,
    due_date       DATE,
    create_date    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    file_path      VARCHAR(255),
    max_marks      DECIMAL(6,2) NOT NULL DEFAULT 100.00,
    CONSTRAINT fk_assignment_subject FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- submissions  ("submit": Student 1-N Submission, "has": Assignment 1-N Submission)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS submissions;
CREATE TABLE submissions (
    submission_id      INT AUTO_INCREMENT PRIMARY KEY,
    assignment_id      INT NOT NULL,
    student_id         INT NOT NULL,
    submission_date    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submission_path    VARCHAR(255),
    description        TEXT,
    marks              DECIMAL(6,2),
    feedback           TEXT,
    checked_file_path  VARCHAR(255),
    status             ENUM('submitted','late','graded','resubmitted') NOT NULL DEFAULT 'submitted',
    UNIQUE KEY uq_assignment_student (assignment_id, student_id),
    CONSTRAINT fk_submission_assignment FOREIGN KEY (assignment_id) REFERENCES assignments(assignment_id) ON DELETE CASCADE,
    CONSTRAINT fk_submission_student   FOREIGN KEY (student_id)    REFERENCES students(student_id)     ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- system_logs  (Admin -> "views" SystemLog)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS system_logs;
CREATE TABLE system_logs (
    log_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NULL,
    action     VARCHAR(255) NOT NULL,
    timestamp  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- reports  (Admin -> "generates" Report)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS reports;
CREATE TABLE reports (
    report_id     INT AUTO_INCREMENT PRIMARY KEY,
    type          VARCHAR(100) NOT NULL,
    generated_by  INT NOT NULL,
    generated_on  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    file_path     VARCHAR(255),
    CONSTRAINT fk_report_admin FOREIGN KEY (generated_by) REFERENCES admins(admin_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- settings  (System Settings screen - simple key/value config)
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS settings;
CREATE TABLE settings (
    setting_key    VARCHAR(50) PRIMARY KEY,
    setting_value  VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

INSERT INTO settings (setting_key, setting_value) VALUES
('school_name', 'My School'),
('allow_late_submission', 'true'),
('max_upload_size_mb', '20');

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Indexes
-- ---------------------------------------------------------------------
CREATE INDEX idx_assignments_subject    ON assignments(subject_id);
CREATE INDEX idx_assignments_teacher    ON assignments(teacher_id);
CREATE INDEX idx_submissions_assignment ON submissions(assignment_id);
CREATE INDEX idx_submissions_student    ON submissions(student_id);
CREATE INDEX idx_enrollments_subject    ON enrollments(subject_id);
CREATE INDEX idx_teaching_subject       ON teaching_assignments(subject_id);
CREATE INDEX idx_logs_timestamp         ON system_logs(timestamp);
CREATE INDEX idx_subjects_class         ON subjects(class_id);
