-- Run only after the services have started once and created their tables.
USE student_db;
INSERT INTO students (name, email, department, phone, date_of_birth)
VALUES ('Sample Student', 'sample.student@example.test', 'Computer Science', '555-0100', '2002-05-14')
ON DUPLICATE KEY UPDATE name = VALUES(name);

USE course_db;
INSERT INTO courses (course_name, course_code, description, credits)
VALUES ('Introduction to Microservices', 'MICRO-101', 'Service-oriented backend development', 3)
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name);
