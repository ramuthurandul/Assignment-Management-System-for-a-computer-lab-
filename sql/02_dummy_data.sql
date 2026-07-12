-- =====================================================================
-- Assignment Management System (AMS) - Dummy Data (v3)
-- Run 01_schema.sql first.
--
-- Subjects now belong to a grade (class_id), e.g. "Grade 10
-- Mathematics" is a different row from "Grade 11 Mathematics". A
-- student can only enroll in a subject whose class_id matches their
-- own class_id - the UI (BrowseSubjectsPanel) enforces this, and the
-- data below is set up to demonstrate it.
--
-- TEST LOGINS (username / password) - passwords are SHA-256 hashed
-- below to match com.ams.util.PasswordUtil, so you can log in immediately:
--   admin    : isuru.b   / admin123
--   teacher  : farah.j   / teach123   (also gayan.r, hasini.dz)
--   student  : alice.p   / stud123    (Grade 10 - also bimal.s)
--   student  : chathuri.f / stud123   (Grade 9)
--   student  : dinesh.k, eshani.w / stud123  (Grade 11)
-- =====================================================================

USE ams_db;

-- ---------------------------------------------------------------------
-- Classes (grades) -> class_id 1..4
-- ---------------------------------------------------------------------
INSERT INTO classes (class_name) VALUES
('Grade 8'),
('Grade 9'),
('Grade 10'),
('Grade 11');

-- ---------------------------------------------------------------------
-- Users (5 students, 3 teachers, 1 admin) -> user_id 1..9
-- Password hashes (SHA-256):
--   'stud123'  -> 19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd
--   'teach123' -> 63cb9c6fa2d65784658539a93ad47f2274a02ddff344537beb97bd399938ad22
--   'admin123' -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- ---------------------------------------------------------------------
INSERT INTO users (full_name, username, password, email, role) VALUES
('Alice Perera',       'alice.p',    '19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd', 'alice.perera@example.com',    'student'),
('Bimal Silva',        'bimal.s',    '19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd', 'bimal.silva@example.com',     'student'),
('Chathuri Fernando',  'chathuri.f', '19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd', 'chathuri.fernando@example.com','student'),
('Dinesh Kumar',       'dinesh.k',   '19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd', 'dinesh.kumar@example.com',    'student'),
('Eshani Wickrama',    'eshani.w',   '19b9dd3e24fad97f47400340f81e118ca3f88be2ee3503b34b9bde0ad5ad7ebd', 'eshani.wickrama@example.com', 'student'),
('Farah Jayasinghe',   'farah.j',    '63cb9c6fa2d65784658539a93ad47f2274a02ddff344537beb97bd399938ad22', 'farah.jayasinghe@example.com','teacher'),
('Gayan Rodrigo',      'gayan.r',    '63cb9c6fa2d65784658539a93ad47f2274a02ddff344537beb97bd399938ad22', 'gayan.rodrigo@example.com',   'teacher'),
('Hasini de Zoysa',    'hasini.dz',  '63cb9c6fa2d65784658539a93ad47f2274a02ddff344537beb97bd399938ad22', 'hasini.dezoysa@example.com',  'teacher'),
('Isuru Bandara',      'isuru.b',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'isuru.bandara@example.com',   'admin');

-- ---------------------------------------------------------------------
-- Students (user_id 1-5) with their grade (class_id)
--   Alice, Bimal    -> Grade 10 (class_id 3)
--   Chathuri        -> Grade 9  (class_id 2)
--   Dinesh, Eshani  -> Grade 11 (class_id 4)
-- ---------------------------------------------------------------------
INSERT INTO students (user_id, class_id) VALUES
(1, 3), (2, 3), (3, 2), (4, 4), (5, 4);

-- ---------------------------------------------------------------------
-- Teachers (user_id 6-8). class_id here is just their "homeroom" (optional) -
-- which subjects they actually teach is governed by teaching_assignments below.
-- ---------------------------------------------------------------------
INSERT INTO teachers (user_id, class_id) VALUES
(6, 3), (7, 4), (8, 3);

-- ---------------------------------------------------------------------
-- Admin (user_id 9)
-- ---------------------------------------------------------------------
INSERT INTO admins (user_id) VALUES (9);

-- ---------------------------------------------------------------------
-- Subjects -> subject_id 1..10, one row per (grade, subject) combination
-- ---------------------------------------------------------------------
INSERT INTO subjects (class_id, subject_name, subject_code, description) VALUES
(1, 'Mathematics',            'MATH8',  'Grade 8 mathematics: fractions, ratios, basic algebra.'),
(1, 'Science',                'SCI8',   'Grade 8 general science.'),
(2, 'Mathematics',            'MATH9',  'Grade 9 mathematics: algebra and geometry.'),
(2, 'English Literature',     'ENG9',   'Grade 9 reading and writing.'),
(3, 'Mathematics',            'MATH10', 'Grade 10 mathematics: algebra, geometry, intro calculus.'),
(3, 'Physics',                'PHY10',  'Grade 10 physics: mechanics and waves.'),
(3, 'Information Technology', 'ICT10',  'Grade 10 programming basics and computer fundamentals.'),
(4, 'Mathematics',            'MATH11', 'Grade 11 mathematics.'),
(4, 'English Literature',     'ENG11',  'Grade 11 reading, essays, and classic literature.'),
(4, 'Physics',                'PHY11',  'Grade 11 physics: mechanics and thermodynamics.');

-- ---------------------------------------------------------------------
-- Teaching assignments (Admin assigns subjects to teachers, "teaches")
-- ---------------------------------------------------------------------
INSERT INTO teaching_assignments (teacher_id, subject_id) VALUES
(1, 5), (1, 6), (1, 8), (1, 10),  -- Farah: MATH10, PHY10, MATH11, PHY11
(2, 4), (2, 9),                   -- Gayan: ENG9, ENG11
(3, 1), (3, 2), (3, 7);           -- Hasini: MATH8, SCI8, ICT10

-- ---------------------------------------------------------------------
-- Enrollments - each student is only enrolled in subjects matching
-- their own grade (this is enforced going forward by the UI, but the
-- seed data follows the same rule for consistency).
-- ---------------------------------------------------------------------
INSERT INTO enrollments (student_id, subject_id) VALUES
(1, 5), (1, 6), (1, 7),   -- Alice  (Grade 10): MATH10, PHY10, ICT10
(2, 5), (2, 6),           -- Bimal  (Grade 10): MATH10, PHY10
(3, 3), (3, 4),           -- Chathuri (Grade 9): MATH9, ENG9
(4, 8), (4, 9), (4, 10),  -- Dinesh (Grade 11): MATH11, ENG11, PHY11
(5, 9), (5, 10);          -- Eshani (Grade 11): ENG11, PHY11

-- ---------------------------------------------------------------------
-- Assignments -> assignment_id 1..5
-- ---------------------------------------------------------------------
INSERT INTO assignments (subject_id, teacher_id, title, description, due_date, file_path, max_marks) VALUES
(5, 1, 'Algebra Problem Set 1',      'Solve the attached 20 algebra problems.',                 '2026-07-20', NULL, 100.00),
(6, 1, 'Newton''s Laws Lab Report',  'Write up the lab results from last week''s experiment.', '2026-07-18', NULL, 50.00),
(9, 2, 'Essay: Symbolism in Poetry', 'Write a 1000-word essay on symbolism in the assigned poems.', '2026-07-25', NULL, 100.00),
(7, 3, 'Intro to Python Exercise',   'Complete exercises 1-10 from the Python basics worksheet.', '2026-07-22', NULL, 100.00),
(5, 1, 'Geometry Quiz Prep',         'Review sheet covering triangles and circles.',            '2026-07-30', NULL, 50.00);

-- ---------------------------------------------------------------------
-- Submissions -> submission_id 1..6
-- ---------------------------------------------------------------------
INSERT INTO submissions
    (assignment_id, student_id, submission_path, description, marks, feedback, checked_file_path, status) VALUES
(1, 1, NULL, 'Completed all 20 problems.',           92.00, 'Great work, minor error in Q14.', NULL, 'graded'),
(1, 2, NULL, 'Attempted 18 of 20 problems.',         78.00, 'Missed the last two questions.',  NULL, 'graded'),
(2, 1, NULL, 'Lab report with graphs attached.',      NULL, NULL, NULL, 'late'),
(3, 4, NULL, 'Essay on symbolism, 1050 words.',      88.00, 'Strong thesis, good examples.',  NULL, 'graded'),
(3, 5, NULL, 'Essay submitted a day early.',          NULL, NULL, NULL, 'submitted'),
(4, 1, NULL, 'All 10 exercises completed.',           NULL, NULL, NULL, 'submitted');

-- ---------------------------------------------------------------------
-- A couple of sample system log entries
-- ---------------------------------------------------------------------
INSERT INTO system_logs (user_id, action) VALUES
(9, 'Admin logged in'),
(9, 'Created subject ICT10');
