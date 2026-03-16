-- ============================================================
--  Hostel Management System - MySQL Database Schema (Updated)
-- ============================================================

DROP DATABASE IF EXISTS hostel_management_db;
CREATE DATABASE hostel_management_db;
USE hostel_management_db;

-- ── Admin ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS admin (
    admin_id   BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL
);

-- ── Room ─────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS room (
    room_id             BIGINT      AUTO_INCREMENT PRIMARY KEY,
    room_number         VARCHAR(20) NOT NULL UNIQUE,
    capacity            INT         NOT NULL CHECK (capacity >= 1),
    availability_status ENUM('AVAILABLE','OCCUPIED','MAINTENANCE')
                        NOT NULL DEFAULT 'AVAILABLE'
);

-- ── Resident ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS resident (
    resident_id      BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    phone            VARCHAR(20)  NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password         VARCHAR(255) NOT NULL DEFAULT 'resident123',
    room_id          BIGINT,
    date_of_join     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    date_of_vacation DATETIME     DEFAULT NULL,
    is_active        BOOLEAN      DEFAULT TRUE,
    CONSTRAINT fk_resident_room
        FOREIGN KEY (room_id) REFERENCES room(room_id)
        ON DELETE SET NULL
);

-- ── Payment ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS payment (
    payment_id     BIGINT        AUTO_INCREMENT PRIMARY KEY,
    resident_id    BIGINT        NOT NULL,
    amount         DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    payment_date   DATE          NOT NULL,
    payment_status ENUM('PENDING','COMPLETED','FAILED','REFUNDED')
                   NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_payment_resident
        FOREIGN KEY (resident_id) REFERENCES resident(resident_id)
        ON DELETE CASCADE
);

-- ── Complaint ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS complaint (
    complaint_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    resident_id           BIGINT NOT NULL,
    complaint_description TEXT   NOT NULL,
    complaint_status      ENUM('OPEN','IN_PROGRESS','RESOLVED','CLOSED')
                          NOT NULL DEFAULT 'OPEN',
    created_date          DATE   NOT NULL,
    CONSTRAINT fk_complaint_resident
        FOREIGN KEY (resident_id) REFERENCES resident(resident_id)
        ON DELETE CASCADE
);

-- ── Resident History ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS resident_history (
    history_id        BIGINT       AUTO_INCREMENT PRIMARY KEY,
    resident_id       BIGINT       NOT NULL,
    name              VARCHAR(100) NOT NULL,
    phone             VARCHAR(20)  NOT NULL,
    email             VARCHAR(150) NOT NULL,
    room_number       VARCHAR(20),
    date_of_join      DATETIME,
    date_of_vacation  DATETIME,
    vacated_by        VARCHAR(100) DEFAULT 'Admin',
    reason            VARCHAR(255) DEFAULT 'Vacated'
);

-- ── Sample Seed Data ─────────────────────────────────────────

-- Admin (plain text password: admin123)
INSERT INTO admin (name, email, password) VALUES
('Super Admin', 'admin@hostel.com', 'admin123');

-- Rooms
INSERT INTO room (room_number, capacity, availability_status) VALUES
('A-101', 2, 'AVAILABLE'),
('A-102', 3, 'AVAILABLE'),
('B-201', 2, 'AVAILABLE'),
('B-202', 4, 'AVAILABLE'),
('C-301', 1, 'MAINTENANCE');

-- Residents (with password, join date, active status)
INSERT INTO resident (name, phone, email, password, room_id, date_of_join, is_active)
VALUES
('Ravi Kumar',   '9876543210', 'ravi@example.com',  'resident123', 1, '2024-06-01 09:00:00', TRUE),
('Priya Sharma', '9123456780', 'priya@example.com', 'resident123', 2, '2024-06-15 10:00:00', TRUE),
('Arjun Singh',  '9988776655', 'arjun@example.com', 'resident123', NULL, '2024-07-01 11:00:00', TRUE);

-- Payments
INSERT INTO payment (resident_id, amount, payment_date, payment_status) VALUES
(1, 5000.00, CURDATE(), 'COMPLETED'),
(2, 4500.00, CURDATE(), 'PENDING');

-- Complaints
INSERT INTO complaint
    (resident_id, complaint_description, complaint_status, created_date)
VALUES
(1, 'Water leakage in bathroom.', 'OPEN',        CURDATE()),
(2, 'WiFi not working in room.',  'IN_PROGRESS', CURDATE());