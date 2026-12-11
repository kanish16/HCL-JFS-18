-- Assignment 5 — sample data for Student, Course, and Enrollment.
-- Run sql/schema.sql before this file.

INSERT INTO Student (student_id, first_name, last_name, date_of_birth) VALUES
    (1, 'Ava', 'Patel', '2004-01-15'),
    (2, 'Liam', 'Chen', '2003-11-02'),
    (3, 'Sofia', 'Garcia', '2004-06-20'),
    (4, 'Noah', 'Williams', '2003-03-11'),
    (5, 'Mia', 'Johnson', '2004-09-05'),
    (6, 'Ethan', 'Brown', '2003-12-19'),
    (7, 'Isabella', 'Davis', '2004-02-28'),
    (8, 'Lucas', 'Wilson', '2003-07-14'),
    (9, 'Amelia', 'Martin', '2004-04-09'),
    (10, 'Oliver', 'Taylor', '2003-10-30');

INSERT INTO Course (course_id, course_code, course_name, credits) VALUES
    (101, 'CS101', 'Introduction to Programming', 3),
    (102, 'DB201', 'Database Systems', 4),
    (103, 'WEB150', 'Web Development', 3),
    (104, 'MATH120', 'Discrete Mathematics', 4),
    (105, 'NET210', 'Computer Networks', 3);

INSERT INTO Enrollment
    (enrollment_id, student_id, course_id, enrollment_date, grade) VALUES
    (1, 1, 101, '2026-09-01', 92),
    (2, 1, 102, '2026-09-01', 88),
    (3, 1, 104, '2026-09-01', 91),
    (4, 2, 101, '2026-09-02', 78),
    (5, 2, 102, '2026-09-02', 82),
    (6, 3, 101, '2026-09-02', 95),
    (7, 3, 103, '2026-09-02', 89),
    (8, 3, 104, '2026-09-02', 93),
    (9, 4, 102, '2026-09-03', 74),
    (10, 4, 105, '2026-09-03', 81),
    (11, 5, 103, '2026-09-03', 97),
    (12, 5, 102, '2026-09-03', 90),
    (13, 6, 101, '2026-09-04', 85),
    (14, 6, 105, '2026-09-04', 87),
    (15, 7, 104, '2026-09-04', 96),
    (16, 7, 103, '2026-09-04', 92),
    (17, 8, 102, '2026-09-05', 79),
    (18, 8, 105, '2026-09-05', 83),
    (19, 9, 103, '2026-09-05', 88);
