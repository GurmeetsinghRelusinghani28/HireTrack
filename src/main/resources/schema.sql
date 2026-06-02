-- =============================================================================
-- HireTrack — Job Application Tracker
-- Database Schema (MySQL 8+)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS hiretrack
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hiretrack;

-- -----------------------------------------------------------------------------
-- Table: applicant
-- Stores people who apply for jobs.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS applicant (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(150) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    phone       VARCHAR(30)  NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_applicant_email UNIQUE (email),
    CONSTRAINT chk_applicant_name CHECK (CHAR_LENGTH(TRIM(name)) > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_applicant_name ON applicant (name);

-- -----------------------------------------------------------------------------
-- Table: job
-- Open roles that applicants can apply to.
-- status_type: OPEN | CLOSED | ON_HOLD (job posting lifecycle)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    title        VARCHAR(200) NOT NULL,
    company      VARCHAR(200) NOT NULL,
    location     VARCHAR(150) NULL,
    status_type  VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_job_title CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CONSTRAINT chk_job_status_type CHECK (status_type IN ('OPEN', 'CLOSED', 'ON_HOLD'))
) ENGINE=InnoDB;

CREATE INDEX idx_job_company ON job (company);
CREATE INDEX idx_job_status_type ON job (status_type);

-- -----------------------------------------------------------------------------
-- Table: application
-- Links an applicant to a job; tracks hiring pipeline status.
-- current_status: Applied → Screening → Interview → Offer | Rejected
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS application (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    applicant_id    BIGINT      NOT NULL,
    job_id          BIGINT      NOT NULL,
    applied_date    DATE        NOT NULL,
    current_status  VARCHAR(30) NOT NULL DEFAULT 'Applied',
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_application_applicant
        FOREIGN KEY (applicant_id) REFERENCES applicant (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_application_job
        FOREIGN KEY (job_id) REFERENCES job (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT uq_application_applicant_job UNIQUE (applicant_id, job_id),
    CONSTRAINT chk_application_status CHECK (
        current_status IN ('Applied', 'Screening', 'Interview', 'Offer', 'Rejected')
    )
) ENGINE=InnoDB;

CREATE INDEX idx_application_applicant_id ON application (applicant_id);
CREATE INDEX idx_application_job_id ON application (job_id);
CREATE INDEX idx_application_current_status ON application (current_status);
CREATE INDEX idx_application_applied_date ON application (applied_date);

-- -----------------------------------------------------------------------------
-- Table: status_log
-- Audit trail: every status change on an application.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS status_log (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    application_id  BIGINT       NOT NULL,
    status          VARCHAR(30)  NOT NULL,
    changed_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes           VARCHAR(500) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_status_log_application
        FOREIGN KEY (application_id) REFERENCES application (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_status_log_status CHECK (
        status IN ('Applied', 'Screening', 'Interview', 'Offer', 'Rejected')
    )
) ENGINE=InnoDB;

CREATE INDEX idx_status_log_application_id ON status_log (application_id);
CREATE INDEX idx_status_log_changed_at ON status_log (changed_at);

-- =============================================================================
-- Sample Data
-- =============================================================================

INSERT INTO applicant (name, email, phone) VALUES
    ('Priya Sharma',   'priya.sharma@email.com',   '+91-9876543210'),
    ('Rahul Mehta',    'rahul.mehta@email.com',    '+91-9123456780'),
    ('Ananya Iyer',    'ananya.iyer@email.com',    NULL),
    ('Vikram Singh',   'vikram.singh@email.com',   '+91-9988776655');

INSERT INTO job (title, company, location, status_type) VALUES
    ('Java Backend Developer', 'eQ Technologic', 'Pune, India',       'OPEN'),
    ('Software Engineer',      'eQ Technologic', 'Pune, India',       'OPEN'),
    ('Full Stack Developer',   'TechNova Labs',  'Bangalore, India',  'OPEN'),
    ('DevOps Engineer',        'CloudAxis Inc',  'Remote',            'ON_HOLD');

INSERT INTO application (applicant_id, job_id, applied_date, current_status) VALUES
    (1, 1, '2026-05-10', 'Interview'),
    (2, 1, '2026-05-12', 'Screening'),
    (3, 2, '2026-05-15', 'Applied'),
    (1, 3, '2026-05-18', 'Offer'),
    (4, 1, '2026-05-20', 'Rejected');

INSERT INTO status_log (application_id, status, changed_at, notes) VALUES
    (1, 'Applied',    '2026-05-10 09:00:00', 'Application submitted online'),
    (1, 'Screening',  '2026-05-12 14:30:00', 'Resume passed initial review'),
    (1, 'Interview',  '2026-05-18 11:00:00', 'Technical round scheduled'),
    (2, 'Applied',    '2026-05-12 10:15:00', 'Application submitted'),
    (2, 'Screening',  '2026-05-16 16:00:00', 'HR phone screen completed'),
    (3, 'Applied',    '2026-05-15 08:45:00', 'New application'),
    (4, 'Applied',    '2026-05-18 13:20:00', 'Application submitted'),
    (4, 'Offer',      '2026-05-22 10:00:00', 'Offer letter sent'),
    (5, 'Applied',    '2026-05-20 09:30:00', 'Application submitted'),
    (5, 'Rejected',   '2026-05-21 17:00:00', 'Did not meet experience requirements');
