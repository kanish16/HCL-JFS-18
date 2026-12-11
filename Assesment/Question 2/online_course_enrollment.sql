

DROP DATABASE IF EXISTS course_enrollment_db;
CREATE DATABASE course_enrollment_db;
USE course_enrollment_db;


-- TASK 1: Create Tables with Primary Keys, Foreign Keys, UNIQUE & CHECK

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL,
    CONSTRAINT chk_student_email CHECK (email LIKE '%@%.%')
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_course_fee CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Active',
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id)
        REFERENCES Student(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id)
        REFERENCES Course(course_id) ON DELETE RESTRICT,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollment_status CHECK (status IN ('Active', 'Completed', 'Dropped', 'Pending'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id)
        REFERENCES Enrollment(enrollment_id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('Completed', 'Pending', 'Failed', 'Refunded'))
);


-- TASK 2: Insert Sample Records (12 Students, 6 Courses, 16 Enrollments, 15 Payments)

-- 2A. Insert 12 Students (Note: Students 111 & 112 have no enrollments for Task 6)
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
(101, 'Aarav Sharma',    'CSE',  'aarav.sharma@college.edu',    '2024-07-15'),
(102, 'Priya Nair',      'ECE',  'priya.nair@college.edu',      '2024-07-16'),
(103, 'Karthik Raja',    'CSE',  'karthik.raja@college.edu',    '2024-07-16'),
(104, 'Divya Menon',     'IT',   'divya.menon@college.edu',     '2024-07-18'),
(105, 'Rohan Verma',     'MECH', 'rohan.verma@college.edu',     '2024-07-19'),
(106, 'Sneha Iyer',      'ECE',  'sneha.iyer@college.edu',      '2024-07-20'),
(107, 'Vikramaditya S',  'IT',   'vikram.s@college.edu',        '2024-07-21'),
(108, 'Ananya Krishnan', 'CSE',  'ananya.k@college.edu',        '2024-07-22'),
(109, 'Manoj Kumar',     'MECH', 'manoj.kumar@college.edu',     '2024-07-23'),
(110, 'Meera Sundaram',  'IT',   'meera.sundaram@college.edu',  '2024-07-24'),
(111, 'Harishankar V',   'EEE',  'harishankar.v@college.edu',   '2024-07-25'),
(112, 'Kavya Balaji',    'CSE',  'kavya.balaji@college.edu',    '2024-07-26');

-- 2B. Insert 6 Courses (Covering < 5000, 5000-20000, and > 20000 ranges)
INSERT INTO Course (course_id, course_name, category, course_fee) VALUES
(201, 'Java Full Stack Development',   'Software Engineering', 18000.00),
(202, 'Database Management & SQL',     'Data Systems',          8500.00),
(203, 'Cloud Computing with AWS',      'Cloud & DevOps',       15000.00),
(204, 'Applied Machine Learning',      'Artificial Intelligence', 24000.00),
(205, 'Git & Linux Essentials',        'Developer Tools',       3500.00),
(206, 'Spring Boot Microservices',     'Backend Architecture', 12000.00);

-- 2C. Insert 16 Enrollments (Courses 201 and 202 have > 3 enrollments for Task 8)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(301, 101, 201, '2026-01-10', 'Active'),
(302, 101, 202, '2026-01-12', 'Completed'),
(303, 102, 201, '2026-01-14', 'Active'),
(304, 103, 201, '2026-01-15', 'Active'),
(305, 103, 203, '2026-01-18', 'Active'),
(306, 103, 206, '2026-01-20', 'Pending'),
(307, 104, 202, '2026-01-22', 'Active'),
(308, 104, 205, '2026-01-25', 'Completed'),
(309, 105, 205, '2026-02-01', 'Active'),
(310, 106, 201, '2026-02-03', 'Active'),
(311, 106, 204, '2026-02-05', 'Pending'),
(312, 107, 202, '2026-02-08', 'Active'),
(313, 108, 201, '2026-02-10', 'Active'),
(314, 108, 202, '2026-02-12', 'Active'),
(315, 109, 203, '2026-02-14', 'Pending'),
(316, 110, 204, '2026-02-15', 'Active');

-- 2D. Insert Payment Records (Includes Completed, Pending, Failed, and missing payment for 315)
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(401, 301, 18000.00, '2026-01-10', 'Completed'),
(402, 302,  8500.00, '2026-01-12', 'Completed'),
(403, 303, 18000.00, '2026-01-14', 'Completed'),
(404, 304, 18000.00, '2026-01-15', 'Completed'),
(405, 305, 15000.00, '2026-01-18', 'Completed'),
(406, 306, 12000.00, '2026-01-20', 'Pending'),
(407, 307,  8500.00, '2026-01-22', 'Completed'),
(408, 308,  3500.00, '2026-01-25', 'Completed'),
(409, 309,  3500.00, '2026-02-01', 'Completed'),
(410, 310, 18000.00, '2026-02-03', 'Completed'),
(411, 311, 24000.00, '2026-02-05', 'Failed'),
(412, 312,  8500.00, '2026-02-08', 'Completed'),
(413, 313, 18000.00, '2026-02-10', 'Completed'),
(414, 314,  8500.00, '2026-02-12', 'Pending'),
(415, 316, 24000.00, '2026-02-15', 'Completed');
-- Note: Enrollment 315 (Manoj Kumar - Cloud Computing with AWS) has no payment record yet.

-- TASK 3: Retrieve students belonging to a particular department using WHERE
SELECT student_id, student_name, department, email, admission_date
FROM Student
WHERE department = 'CSE'
ORDER BY student_name;

-- TASK 4: Display courses with fees between ₹5,000 and ₹20,000 using BETWEEN
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC;

-- TASK 5: Retrieve students enrolled in multiple courses using INNER JOIN
SELECT 
    s.student_id,
    s.student_name,
    s.department,
    COUNT(e.enrollment_id) AS total_courses_enrolled
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.enrollment_id) > 1
ORDER BY total_courses_enrolled DESC, s.student_name ASC;

-- TASK 6: Display all students, including those not enrolled in any course, using LEFT JOIN
SELECT 
    s.student_id,
    s.student_name,
    s.department,
    COALESCE(c.course_name, 'Not Enrolled') AS enrolled_course,
    COALESCE(e.status, 'N/A') AS enrollment_status
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c ON e.course_id = c.course_id
ORDER BY s.student_id;

-- TASK 7: Generate a course-wise enrollment report using GROUP BY and COUNT()
SELECT 
    c.course_id,
    c.course_name,
    c.category,
    c.course_fee,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category, c.course_fee
ORDER BY total_enrollments DESC;

-- TASK 8: Display courses having more than three enrollments using HAVING
SELECT 
    c.course_id,
    c.course_name,
    c.category,
    COUNT(e.enrollment_id) AS enrollment_count
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
HAVING COUNT(e.enrollment_id) > 3
ORDER BY enrollment_count DESC;

-- TASK 9: Calculate the total revenue collected from successful payments using SUM()
SELECT 
    COUNT(payment_id) AS successful_transactions,
    SUM(amount) AS total_revenue_collected
FROM Payment
WHERE payment_status = 'Completed';

-- TASK 10: Create a VIEW to display student name, course name, enrollment date, and payment status
CREATE OR REPLACE VIEW vw_student_enrollment_payment AS
SELECT 
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.status AS enrollment_status,
    COALESCE(p.payment_status, 'Unpaid') AS payment_status,
    COALESCE(p.amount, c.course_fee) AS fee_amount
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id;

-- Query the View to verify output
SELECT * FROM vw_student_enrollment_payment ORDER BY enrollment_date;

-- TASK 11: Create an INDEX to improve student enrollment search performance
CREATE INDEX idx_enrollment_student_course_date 
ON Enrollment (student_id, course_id, enrollment_date);

-- Verify index usage via EXPLAIN
EXPLAIN SELECT * FROM Enrollment WHERE student_id = 103 AND course_id = 201;

-- TASK 12: Demonstrate a transaction using COMMIT and ROLLBACK
-- Scenario A: Successful enrollment + payment committed atomically
START TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (317, 111, 202, '2026-03-01', 'Active');

INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (416, 317, 8500.00, '2026-03-01', 'Completed');

COMMIT;

-- Scenario B: Simulated payment failure rolled back to preserve atomicity
START TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (318, 112, 201, '2026-03-02', 'Active');

-- Suppose payment gateway fails or amount is invalid; roll back entire transaction
ROLLBACK;

-- Confirm Enrollment 317 exists while Enrollment 318 was cleanly rolled back
SELECT * FROM Enrollment WHERE enrollment_id IN (317, 318);

-- TASK 13: Identify students who have enrolled but not completed payment
SELECT 
    s.student_id,
    s.student_name,
    s.email,
    c.course_name,
    e.enrollment_id,
    e.enrollment_date,
    COALESCE(p.payment_status, 'No Payment Record') AS current_payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c ON e.course_id = c.course_id
LEFT JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL 
   OR p.payment_status <> 'Completed'
ORDER BY s.student_id;