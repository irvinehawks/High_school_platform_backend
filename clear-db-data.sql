-- Clear all data from H2 database tables while preserving schema
-- This script deletes all records from all tables in the correct order to respect foreign keys
-- Run this via H2 Console: http://localhost:8080/h2-console
-- JDBC URL: jdbc:h2:file:./data/siyansundu_db
-- Username: sa
-- Password: password

-- Disable referential integrity checks temporarily (H2 specific)
SET REFERENTIAL_INTEGRITY FALSE;

-- Delete from child/junction tables first
DELETE FROM assignment_submissions;
DELETE FROM results;
DELETE FROM parent_students;
DELETE FROM student_subjects;
DELETE FROM class_subjects;
DELETE FROM teacher_subjects;
DELETE FROM teacher_classes;

-- Delete from main entity tables
DELETE FROM assignments;
DELETE FROM exams;
DELETE FROM timetables;
DELETE FROM students;
DELETE FROM teachers;
DELETE FROM parents;
DELETE FROM school_classes;
DELETE FROM subjects;

-- Delete users last (as other entities may reference it)
DELETE FROM users;

-- Re-enable referential integrity checks
SET REFERENTIAL_INTEGRITY TRUE;

-- Reset auto-increment sequences (H2 specific)
ALTER TABLE users ALTER COLUMN id RESTART WITH 1;
ALTER TABLE students ALTER COLUMN id RESTART WITH 1;
ALTER TABLE teachers ALTER COLUMN id RESTART WITH 1;
ALTER TABLE parents ALTER COLUMN id RESTART WITH 1;
ALTER TABLE school_classes ALTER COLUMN id RESTART WITH 1;
ALTER TABLE subjects ALTER COLUMN id RESTART WITH 1;
ALTER TABLE assignments ALTER COLUMN id RESTART WITH 1;
ALTER TABLE assignment_submissions ALTER COLUMN id RESTART WITH 1;
ALTER TABLE exams ALTER COLUMN id RESTART WITH 1;
ALTER TABLE results ALTER COLUMN id RESTART WITH 1;
ALTER TABLE timetables ALTER COLUMN id RESTART WITH 1;
ALTER TABLE class_subjects ALTER COLUMN id RESTART WITH 1;
ALTER TABLE student_subjects ALTER COLUMN id RESTART WITH 1;
ALTER TABLE teacher_subjects ALTER COLUMN id RESTART WITH 1;
ALTER TABLE teacher_classes ALTER COLUMN id RESTART WITH 1;
ALTER TABLE parent_students ALTER COLUMN id RESTART WITH 1;

