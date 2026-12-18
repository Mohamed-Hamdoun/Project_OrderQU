-- ===========================================================================
--  Smart University Queue Management System - MySQL 8.x schema
--  Student Affairs Department / tuition fee payment queue
--
--  Usage:
--    mysql -u root -p < database/schema.sql
--
--  Then point the backend at it (see backend/src/main/resources/application-mysql.yml):
--    DB_URL=jdbc:mysql://localhost:3306/university_queue?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
--    DB_USERNAME=queue_app
--    DB_PASSWORD=<your password>
--
--  The first administrator account is created automatically by the backend on
--  first start (username/password from BOOTSTRAP_ADMIN_* environment variables),
--  so no password hash is written into this file.
-- ===========================================================================

CREATE DATABASE IF NOT EXISTS university_queue
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE university_queue;

-- ---------------------------------------------------------------------------
-- admins : staff accounts that may sign in to the dashboard
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,               -- BCrypt hash, never plain text
    full_name     VARCHAR(120) NOT NULL,
    role          VARCHAR(30)  NOT NULL DEFAULT 'ADMIN',
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_admins_username (username)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------------
-- students : one row per student record (full CRUD from the admin UI)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    university_id VARCHAR(20)  NOT NULL,               -- e.g. CS-2021-001
    full_name     VARCHAR(120) NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    department    VARCHAR(60)  NOT NULL,
    academic_year INT          NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_students_university_id (university_id),
    UNIQUE KEY uk_students_email (email),
    KEY idx_students_department (department),
    CONSTRAINT chk_students_academic_year CHECK (academic_year BETWEEN 1 AND 6)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------------
-- queue_tickets : a student's place in the payment queue
--
--   status      : WAITING | IN_PROGRESS | COMPLETED | CANCELLED
--   active_flag : 1 while the ticket is WAITING or IN_PROGRESS, NULL once it is
--                 COMPLETED or CANCELLED. The unique key uk_student_active makes
--                 the database itself reject a second active ticket for the same
--                 student, because MySQL allows several NULLs in a unique index.
--   queue_number: restarts at 1 every day; uk_queue_day_number keeps it unique
--                 inside a day and gives the queue its order.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS queue_tickets (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    queue_number INT         NOT NULL,
    queue_date   DATE        NOT NULL,
    student_id   BIGINT      NOT NULL,
    status       VARCHAR(20) NOT NULL,
    created_at   DATETIME(6) NOT NULL,
    called_at    DATETIME(6) NULL,
    closed_at    DATETIME(6) NULL,
    served_by    VARCHAR(120) NULL,
    notes        VARCHAR(255) NULL,
    active_flag  INT         NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_queue_day_number (queue_date, queue_number),
    UNIQUE KEY uk_student_active (student_id, active_flag),
    KEY idx_queue_status_date (status, queue_date),
    CONSTRAINT fk_queue_tickets_student FOREIGN KEY (student_id)
        REFERENCES students (id) ON DELETE CASCADE,
    CONSTRAINT chk_queue_tickets_status
        CHECK (status IN ('WAITING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------------
-- queue_counters : one row per day, issues the next queue number.
-- Read with SELECT ... FOR UPDATE so two registrations never share a number.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS queue_counters (
    queue_date  DATE NOT NULL,
    last_number INT  NOT NULL,
    PRIMARY KEY (queue_date)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------------
-- Optional: create the application database user
-- ---------------------------------------------------------------------------
-- CREATE USER IF NOT EXISTS 'queue_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON university_queue.* TO 'queue_app'@'localhost';
-- FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------------
-- Optional: create an extra administrator by hand (generate the hash with
-- BCrypt in the backend or any BCrypt tool, never store a clear password):
-- ---------------------------------------------------------------------------
-- INSERT INTO admins (username, password_hash, full_name, role, enabled, created_at)
-- VALUES ('frontdesk', '$2a$10$REPLACE_WITH_A_REAL_BCRYPT_HASH', 'Front Desk', 'ADMIN', TRUE, NOW(6));
